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
package org.eclipse.capella.diagram.ocb.view;

import static org.assertj.core.api.Assertions.assertThat;
import org.eclipse.capella.diagram.ocb.view.services.OCBDiagramCreationService;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.tests.diagrams.IDiagramTests;
import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.junit.jupiter.api.Test;

/**
 * Tests OCB creation tool preconditions.
 *
 * @author tbezierslafosse
 */
public class OCBDiagramCreationServiceTests extends AbstractSemanticTests implements IDiagramTests {

    private final CommonCreationService creationService = new CommonCreationService();

    @Test
    public void canCreateInvolvementShouldValidateEndpointsAndRejectDuplicates() {
        var service = new OCBDiagramCreationService();
        var context = this.capellaModel.getOperationalAnalysisPerspective().getElement();
        var capability = this.creationService.createCapability(context);
        var actor = this.creationService.createActor(context);
        var component = this.creationService.createComponent(context);

        assertThat(service.canCreateInvolvement(capability, actor)).isTrue();
        assertThat(service.canCreateInvolvement(capability, component)).isTrue();
        assertThat(service.canCreateInvolvement(actor, capability)).isFalse();
        assertThat(service.canCreateInvolvement(capability, capability)).isFalse();

        this.creationService.createCapabilityInvolvement(capability, actor);

        assertThat(service.canCreateInvolvement(capability, actor)).isFalse();
    }

    @Test
    public void canCreateInvolvementShouldRejectMissingAndMissionSources() {
        var context = this.capellaModel.getOperationalAnalysisPerspective().getElement();
        var mission = this.creationService.createMission(context);
        var actor = this.creationService.createActor(context);
        var service = new OCBDiagramCreationService();

        assertThat(service.canCreateInvolvement(null, actor)).isFalse();
        assertThat(service.canCreateInvolvement(mission, actor)).isFalse();
        assertThat(service.canCreateInvolvement(mission, null)).isFalse();
    }
}
