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
package org.eclipse.capella.application.controllers.browser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.eclipse.sirius.components.trees.tests.TreeEventPayloadConsumer.assertRefreshedTreeThat;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import org.eclipse.capella.AbstractIntegrationTests;
import org.eclipse.capella.CapellaProjectData;
import org.eclipse.capella.GivenCapellaServer;
import org.eclipse.capella.application.configuration.details.view.CapellaDetailsViewProvider;
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.capella.tests.trees.navigation.TreeNavigator;
import org.eclipse.sirius.components.collaborative.browser.dto.ModelBrowserEventInput;
import org.eclipse.sirius.components.collaborative.trees.services.api.ITreeQueryService;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.sirius.components.core.api.SuccessPayload;
import org.eclipse.sirius.components.core.api.variables.CoreVariables;
import org.eclipse.sirius.components.forms.description.IfDescription;
import org.eclipse.sirius.components.graphql.tests.ExecuteEditingContextFunctionInput;
import org.eclipse.sirius.components.graphql.tests.api.IExecuteEditingContextFunctionRunner;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.trees.TreeItem;
import org.eclipse.sirius.components.widget.reference.ReferenceWidgetDescription;
import org.eclipse.sirius.web.tests.services.api.IGivenInitialServerState;
import org.eclipse.sirius.web.tests.services.modelbrowser.ModelBrowserEventSubscriptionRunner;
import org.eclipse.sirius.web.tests.services.representation.RepresentationIdBuilder;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.tree.explorer.view.reference.SysONReferenceWidgetModelBrowserTreeDescriptionProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import reactor.test.StepVerifier;

/**
 * Checks the Capella hierarchy and icons in reference and duplication browsers.
 * SysON reference widgets retain their native hierarchy alongside Capella-specific widgets.
 *
 * @author tbezierslafosse
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CapellaModelBrowserTreeTests extends AbstractIntegrationTests {

    @Autowired
    private IGivenInitialServerState givenInitialServerState;

    @Autowired
    private RepresentationIdBuilder representationIdBuilder;

    @Autowired
    private ModelBrowserEventSubscriptionRunner modelBrowserEventSubscriptionRunner;

    @Autowired
    private ITreeQueryService treeQueryService;

    @Autowired
    private CapellaDetailsViewProvider detailsViewProvider;

    @Autowired
    private IExecuteEditingContextFunctionRunner executeEditingContextFunctionRunner;

    @Autowired
    private IObjectSearchService objectSearchService;

    @BeforeEach
    public void initializeServer() {
        this.givenInitialServerState.initialize();
    }

    @Test
    @DisplayName("Given a Capella project, when opening a Details reference browser, then the Capella model hierarchy and icons are displayed")
    @GivenCapellaServer
    public void openingReferenceBrowserShouldDisplayCapellaTree() {
        var input = this.getModelBrowserInputFromOwnerAndReferenceWidgetLabel("reference", CapellaProjectData.SemanticIds.SYSTEM_PAR_ID, "Allocated Functions",
                List.of(CapellaProjectData.CAPELLA_DOCUMENT_ID, CapellaProjectData.SemanticIds.CAPELLA_MODEL_OCC_ID));

        StepVerifier.create(this.modelBrowserEventSubscriptionRunner.run(input).flux())
                .consumeNextWith(assertRefreshedTreeThat(tree -> {
                    var model = this.treeQueryService.findTreeItem(tree, CapellaProjectData.SemanticIds.CAPELLA_MODEL_OCC_ID).orElseThrow();
                    var architecture = this.treeQueryService.findTreeItem(tree, CapellaProjectData.SemanticIds.LOGICAL_ARCHITECTURE_PAC_ID).orElseThrow();

                    assertThat(tree.getChildren()).extracting(TreeItem::getId).containsExactly(CapellaProjectData.CAPELLA_DOCUMENT_ID);
                    assertThat(model.getChildren()).extracting(item -> item.getLabel().toString())
                            .contains("Operational Analysis", "System Analysis", "Logical Architecture");
                    assertThat(architecture.getIconURL()).containsExactly("/icons/full/obj16/LogicalArchitecture.svg");
                }))
                .thenCancel()
                .verify(Duration.ofSeconds(10));
    }

    @Test
    @DisplayName("Given a component, when opening its allocated functions browser, then only functions from the same perspective are selectable")
    @GivenCapellaServer
    public void openingReferenceBrowserOnSamePerspectiveReference() {
        var input = this.getModelBrowserInputFromOwnerAndReferenceWidgetLabel("reference", CapellaProjectData.SemanticIds.SYSTEM_PAR_ID_2, "Allocated Functions",
                List.of(CapellaProjectData.CAPELLA_DOCUMENT_ID, CapellaProjectData.SemanticIds.CAPELLA_MODEL_OCC_ID,
                        CapellaProjectData.SemanticIds.OPERATIONAL_ANALYSIS_PAC_ID, CapellaProjectData.SemanticIds.FUNCTIONS_PAC_ID,
                        CapellaProjectData.SemanticIds.SYSTEM_ANALYSIS_PAC_ID, CapellaProjectData.SemanticIds.FUNCTIONS_PAC_ID_2,
                        CapellaProjectData.SemanticIds.LOGICAL_ARCHITECTURE_PAC_ID, CapellaProjectData.SemanticIds.FUNCTIONS_PAC_ID_3,
                        CapellaProjectData.SemanticIds.PHYSICAL_ARCHITECTURE_PAC_ID, CapellaProjectData.SemanticIds.FUNCTIONS_PAC_ID_4,
                        CapellaProjectData.SemanticIds.EPBS_ARCHITECTURE_PAC_ID, CapellaProjectData.SemanticIds.FUNCTIONS_PAC_ID_5,
                        CapellaProjectData.SemanticIds.ROOT_FUNCTION_ACT_ID_3));
        var subscription = this.modelBrowserEventSubscriptionRunner.run(input);
        assertThat(subscription.errors()).isEmpty();

        Consumer<Object> initialTreeConsumer = assertRefreshedTreeThat(tree -> {
            var functionIds = List.of(CapellaProjectData.SemanticIds.ROOT_FUNCTION_ACT_ID,
                    CapellaProjectData.SemanticIds.ROOT_FUNCTION_ACT_ID_2,
                    CapellaProjectData.SemanticIds.ROOT_FUNCTION_ACT_ID_3,
                    CapellaProjectData.SemanticIds.ROOT_FUNCTION_ACT_ID_4,
                    CapellaProjectData.SemanticIds.ROOT_FUNCTION_ACT_ID_5,
                    CapellaProjectData.SemanticIds.SEND_DATA_FUNCTION_ID,
                    CapellaProjectData.SemanticIds.RECEIVE_DATA_FUNCTION_ID);
            // All the functions are visible in the tree.
            assertThat(functionIds).allSatisfy(id -> assertThat(this.treeQueryService.findTreeItem(tree, id)).isPresent());

            var selectableItems = new TreeNavigator(tree).getAllTreeItems().stream()
                    .filter(TreeItem::isSelectable)
                    .toList();

            assertThat(selectableItems)
                    .extracting(TreeItem::getId)
                    .containsExactly(CapellaProjectData.SemanticIds.SEND_DATA_FUNCTION_ID, CapellaProjectData.SemanticIds.RECEIVE_DATA_FUNCTION_ID);
        });

        StepVerifier.create(subscription.flux())
                .consumeNextWith(initialTreeConsumer)
                .thenCancel()
                .verify(Duration.ofSeconds(10));
    }

    @Test
    @DisplayName("Given an allocated function, when opening its component's allocation browser, then the function is visible and cannot be selected")
    @GivenCapellaServer
    public void openingReferenceBrowserShouldNotAllowSelectingAllocatedFunctions() {
        // This initialization should be removed once we have a proper test model (see #348)
        var allocate = new ExecuteEditingContextFunctionInput(UUID.randomUUID(), CapellaProjectData.EDITING_CONTEXT_ID, (editingContext, functionInput) -> {
            var component = (PartUsage) this.objectSearchService.getObject(editingContext, CapellaProjectData.SemanticIds.SYSTEM_PAR_ID_2).orElseThrow();
            var function = (ActionUsage) this.objectSearchService.getObject(editingContext, CapellaProjectData.SemanticIds.SEND_DATA_FUNCTION_ID).orElseThrow();
            new CommonUpdateService().setAllocatingComponent(function, component);
            return new SuccessPayload(functionInput.id());
        });
        assertThat(this.executeEditingContextFunctionRunner.execute(allocate).block(Duration.ofSeconds(10))).isInstanceOf(SuccessPayload.class);
        var input = this.getModelBrowserInputFromOwnerAndReferenceWidgetLabel("reference", CapellaProjectData.SemanticIds.SYSTEM_PAR_ID_2, "Allocated Functions",
                List.of(CapellaProjectData.CAPELLA_DOCUMENT_ID, CapellaProjectData.SemanticIds.CAPELLA_MODEL_OCC_ID,
                        CapellaProjectData.SemanticIds.LOGICAL_ARCHITECTURE_PAC_ID, CapellaProjectData.SemanticIds.FUNCTIONS_PAC_ID_3,
                        CapellaProjectData.SemanticIds.ROOT_FUNCTION_ACT_ID_3));

        Consumer<Object> initialTreeConsumer = assertRefreshedTreeThat(tree -> {
            var function = this.treeQueryService.findTreeItem(tree, CapellaProjectData.SemanticIds.SEND_DATA_FUNCTION_ID);
            assertThat(function).isPresent()
                    .get()
                    .satisfies(item -> assertThat(item.isSelectable()).isFalse());
        });

        StepVerifier.create(this.modelBrowserEventSubscriptionRunner.run(input).flux())
                .consumeNextWith(initialTreeConsumer)
                .thenCancel()
                .verify(Duration.ofSeconds(10));
    }

    @Test
    @DisplayName("Given a component in the LA perspective, when opening its realized system components browser, then only components of the SA perspective are selectable")
    @GivenCapellaServer
    public void openingReferenceBrowserOnCrossPerspectiveReference() {
        var input = this.getModelBrowserInputFromOwnerAndReferenceWidgetLabel("reference", CapellaProjectData.SemanticIds.SYSTEM_PAR_ID_2, "Realized System Components",
                List.of(CapellaProjectData.CAPELLA_DOCUMENT_ID, CapellaProjectData.SemanticIds.CAPELLA_MODEL_OCC_ID,
                        CapellaProjectData.SemanticIds.OPERATIONAL_ANALYSIS_PAC_ID, CapellaProjectData.SemanticIds.STRUCTURE_PAC_ID,
                        CapellaProjectData.SemanticIds.SYSTEM_ANALYSIS_PAC_ID, CapellaProjectData.SemanticIds.STRUCTURE_PAC_ID_2,
                        CapellaProjectData.SemanticIds.LOGICAL_ARCHITECTURE_PAC_ID, CapellaProjectData.SemanticIds.STRUCTURE_PAC_ID_3,
                        CapellaProjectData.SemanticIds.PHYSICAL_ARCHITECTURE_PAC_ID, CapellaProjectData.SemanticIds.STRUCTURE_PAC_ID_4,
                        CapellaProjectData.SemanticIds.EPBS_ARCHITECTURE_PAC_ID, CapellaProjectData.SemanticIds.STRUCTURE_PAC_ID_5));
        var subscription = this.modelBrowserEventSubscriptionRunner.run(input);
        assertThat(subscription.errors()).isEmpty();

        Consumer<Object> initialTreeConsumer = assertRefreshedTreeThat(tree -> {
            var systemIds = List.of(CapellaProjectData.SemanticIds.SYSTEM_PAR_ID,
                    CapellaProjectData.SemanticIds.SYSTEM_PAR_ID_2,
                    CapellaProjectData.SemanticIds.SYSTEM_PAR_ID_3,
                    CapellaProjectData.SemanticIds.SYSTEM_PAR_ID_4);
            // All the systems are visible in the tree.
            assertThat(systemIds).allSatisfy(id -> assertThat(this.treeQueryService.findTreeItem(tree, id)).isPresent());

            var selectableItems = new TreeNavigator(tree).getAllTreeItems().stream()
                    .filter(TreeItem::isSelectable)
                    .toList();

            assertThat(selectableItems)
                    .extracting(TreeItem::getId)
                    .containsExactly(CapellaProjectData.SemanticIds.SYSTEM_PAR_ID);
        });

        StepVerifier.create(subscription.flux())
                .consumeNextWith(initialTreeConsumer)
                .thenCancel()
                .verify(Duration.ofSeconds(10));
    }

    @Test
    @DisplayName("Given a Capella reference widget, when choosing a creation container, then the Capella model hierarchy is displayed")
    @GivenCapellaServer
    public void openingCapellaReferenceCreationBrowserShouldDisplayCapellaContainers() {
        var input = this.getModelBrowserInputFromOwnerAndReferenceWidgetLabel("container", CapellaProjectData.SemanticIds.SYSTEM_PAR_ID, "Allocated Functions",
                List.of(CapellaProjectData.CAPELLA_DOCUMENT_ID, CapellaProjectData.SemanticIds.CAPELLA_MODEL_OCC_ID));

        StepVerifier.create(this.modelBrowserEventSubscriptionRunner.run(input).flux())
                .consumeNextWith(assertRefreshedTreeThat(tree -> {
                    var model = this.treeQueryService.findTreeItem(tree, CapellaProjectData.SemanticIds.CAPELLA_MODEL_OCC_ID).orElseThrow();
                    assertThat(model.getChildren()).extracting(item -> item.getLabel().toString())
                            .contains("Operational Analysis", "System Analysis", "Logical Architecture");
                }))
                .thenCancel()
                .verify(Duration.ofSeconds(10));
    }

    @Test
    @DisplayName("Given a Capella project, when opening a Core reference browser, then the SysON tree remains available")
    @GivenCapellaServer
    public void openingCoreReferenceBrowserShouldPreserveSysONTreeAndLibraries() {
        var representationId = this.representationIdBuilder.buildModelBrowserRepresentationId(
                "reference",
                "siriusComponents://semantic?domain=sysml&entity=OccurrenceDefinition",
                "siriusComponents://semantic?domain=sysml&entity=Package",
                CapellaProjectData.SemanticIds.CAPELLA_MODEL_OCC_ID,
                "core-reference-widget",
                false,
                List.of(CapellaProjectData.CAPELLA_DOCUMENT_ID));
        var input = new ModelBrowserEventInput(UUID.randomUUID(), CapellaProjectData.EDITING_CONTEXT_ID, representationId);

        StepVerifier.create(this.modelBrowserEventSubscriptionRunner.run(input).flux())
                .consumeNextWith(assertRefreshedTreeThat(tree -> {
                    assertThat(tree.getDescriptionId()).isEqualTo(SysONReferenceWidgetModelBrowserTreeDescriptionProvider.DESCRIPTION_ID);
                }))
                .thenCancel()
                .verify(Duration.ofSeconds(10));
    }

    @Test
    @DisplayName("Given a Capella function, when opening the duplication browser, then Capella containers are displayed")
    @GivenCapellaServer
    public void openingDuplicationBrowserShouldDisplayCapellaContainers() {
        var representationId = this.representationIdBuilder.buildModelBrowserRepresentationId(
                "container",
                "siriusComponents://semantic?domain=sysml&entity=ActionUsage",
                "siriusComponents://semantic?domain=sysml&entity=Namespace",
                CapellaProjectData.SemanticIds.SEND_DATA_FUNCTION_ID,
                "duplicate-target-browser",
                true,
                List.of(CapellaProjectData.CAPELLA_DOCUMENT_ID, CapellaProjectData.SemanticIds.CAPELLA_MODEL_OCC_ID,
                        CapellaProjectData.SemanticIds.LOGICAL_ARCHITECTURE_PAC_ID, CapellaProjectData.SemanticIds.FUNCTIONS_PAC_ID_3));
        var input = new ModelBrowserEventInput(UUID.randomUUID(), CapellaProjectData.EDITING_CONTEXT_ID, representationId);

        StepVerifier.create(this.modelBrowserEventSubscriptionRunner.run(input).flux())
                .consumeNextWith(assertRefreshedTreeThat(tree -> {
                    var container = this.treeQueryService.findTreeItem(tree, CapellaProjectData.SemanticIds.ROOT_FUNCTION_ACT_ID_3).orElseThrow();
                    assertThat(container.getLabel().toString()).isEqualTo("Root Function");
                    assertThat(container.getIconURL()).containsExactly("/icons/full/obj16/LogicalFunction.svg");
                }))
                .thenCancel()
                .verify(Duration.ofSeconds(10));
    }

    private ModelBrowserEventInput getModelBrowserInputFromOwnerAndReferenceWidgetLabel(String browserType, String ownerId, String referenceWidgetLabel, List<String> expandedIds) {
        var browserInput = new AtomicReference<ModelBrowserEventInput>();
        var input = new ExecuteEditingContextFunctionInput(UUID.randomUUID(), CapellaProjectData.EDITING_CONTEXT_ID, (editingContext, functionInput) -> {
            var variableManager = new VariableManager();
            variableManager.put(RepresentationVariables.SELF.name(), this.objectSearchService.getObject(editingContext, ownerId).orElseThrow());
            variableManager.put(CoreVariables.EDITING_CONTEXT.name(), editingContext);
            var referenceWidgetDescription = this.detailsViewProvider.getPageDescriptions(editingContext).stream()
                .flatMap(page -> page.getGroupDescriptions().stream())
                .flatMap(group -> group.getControlDescriptions().stream())
                .filter(IfDescription.class::isInstance)
                .map(IfDescription.class::cast)
                .flatMap(conditional -> conditional.getControlDescriptions().stream())
                .filter(ReferenceWidgetDescription.class::isInstance)
                .map(ReferenceWidgetDescription.class::cast)
                    .filter(description -> referenceWidgetLabel.equals(description.getLabelProvider().apply(variableManager)))
                    .findFirst().orElseThrow();
            // Create the input inside the editing context function: it relies on providers that have to be evaluated on the same variable manager.
            var representationId = this.representationIdBuilder.buildModelBrowserRepresentationId(
                    browserType,
                    referenceWidgetDescription.getOwnerKindProvider().apply(variableManager),
                    referenceWidgetDescription.getReferenceKindProvider().apply(variableManager),
                    referenceWidgetDescription.getOwnerIdProvider().apply(variableManager),
                    URLEncoder.encode(referenceWidgetDescription.getId(), StandardCharsets.UTF_8),
                    referenceWidgetDescription.getIsContainmentProvider().apply(variableManager),
                    expandedIds);
            browserInput.set(new ModelBrowserEventInput(UUID.randomUUID(), CapellaProjectData.EDITING_CONTEXT_ID, representationId));
            return new SuccessPayload(functionInput.id());
        });
        assertThat(this.executeEditingContextFunctionRunner.execute(input).block(Duration.ofSeconds(10))).isInstanceOf(SuccessPayload.class);
        return browserInput.get();
    }
}
