/*******************************************************************************
 * Copyright (c) 2026 Obeo.
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Obeo - initial API and implementation
 *******************************************************************************/

package org.eclipse.capella.application.controllers.forms;

import static org.assertj.core.api.Assertions.assertThat;
import static org.eclipse.sirius.components.forms.tests.FormEventPayloadConsumer.assertRefreshedFormThat;

import com.jayway.jsonpath.JsonPath;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import org.eclipse.capella.AbstractIntegrationTests;
import org.eclipse.capella.CapellaProjectData;
import org.eclipse.capella.GivenCapellaServer;
import org.eclipse.sirius.components.collaborative.forms.dto.FormRefreshedEventPayload;
import org.eclipse.sirius.components.forms.tests.navigation.FormNavigator;
import org.eclipse.sirius.components.widget.reference.ReferenceWidget;
import org.eclipse.sirius.components.widget.reference.tests.graphql.ReferenceValueOptionsQueryRunner;
import org.eclipse.sirius.web.application.views.details.dto.DetailsEventInput;
import org.eclipse.sirius.web.tests.graphql.DetailsEventSubscriptionRunner;
import org.eclipse.sirius.web.tests.services.api.IGivenInitialServerState;
import org.eclipse.sirius.web.tests.services.representation.RepresentationIdBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import reactor.test.StepVerifier;

/**
 * Integration tests of the Capella reference widgets in the Details view.
 *
 * @author gdaniel
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ReferenceWidgetIntegrationTests extends AbstractIntegrationTests {

    @Autowired
    private IGivenInitialServerState givenInitialServerState;

    @Autowired
    private RepresentationIdBuilder representationIdBuilder;

    @Autowired
    private DetailsEventSubscriptionRunner detailsEventSubscriptionRunner;

    @Autowired
    private ReferenceValueOptionsQueryRunner referenceValueOptionsQueryRunner;

    @BeforeEach
    public void setup() {
        this.givenInitialServerState.initialize();
    }

    @Test
    @DisplayName("Given a reference widget owned by a component, when querying its value options, then only the values from the same perspective are returned")
    @GivenCapellaServer
    public void getValueOptionsOnComponent() {
        var representationId = this.representationIdBuilder.buildDetailsRepresentationId(List.of(CapellaProjectData.SemanticIds.SYSTEM_PAR_ID_2));
        var input = new DetailsEventInput(UUID.randomUUID(), CapellaProjectData.EDITING_CONTEXT_ID, representationId);
        var subscription = this.detailsEventSubscriptionRunner.run(input);
        assertThat(subscription.errors()).isEmpty();
        var flux = subscription.flux()
                .filter(FormRefreshedEventPayload.class::isInstance);

        var formId = new AtomicReference<String>();
        var referenceWidgetId = new AtomicReference<String>();

        Consumer<Object> initialFormContentConsumer = assertRefreshedFormThat(form -> {
            formId.set(form.getId());
            var referenceWidget = new FormNavigator(form)
                    .page("Capella")
                    .group("Properties")
                    .findWidget("Allocated Functions", ReferenceWidget.class);
            referenceWidgetId.set(referenceWidget.getId());
        });

        Runnable requestReferenceValueOptions = () -> {
            var result = this.referenceValueOptionsQueryRunner.run(Map.of(
                    "editingContextId", CapellaProjectData.EDITING_CONTEXT_ID,
                    "representationId", formId.get(),
                    "referenceWidgetId", referenceWidgetId.get()
            ));
            assertThat(result.errors()).isEmpty();

            List<String> optionIds = JsonPath.read(result.data(), "$.data.viewer.editingContext.representation.description.referenceValueOptions[*].id");
            assertThat(optionIds).containsExactly(CapellaProjectData.SemanticIds.SEND_DATA_FUNCTION_ID, CapellaProjectData.SemanticIds.RECEIVE_DATA_FUNCTION_ID);
        };

        StepVerifier.create(flux)
                .consumeNextWith(initialFormContentConsumer)
                .then(requestReferenceValueOptions)
                .thenCancel()
                .verify(Duration.ofSeconds(10));
    }
}
