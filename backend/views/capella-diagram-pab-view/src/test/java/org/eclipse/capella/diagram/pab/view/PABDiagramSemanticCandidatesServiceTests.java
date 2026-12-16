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

package org.eclipse.capella.diagram.pab.view;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.eclipse.capella.diagram.pab.view.nodes.behavior.BehaviorComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.services.PABDiagramSemanticCandidatesService;
import org.eclipse.capella.model.services.physical.architecture.PAMutationService;
import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.tests.diagrams.IDiagramTests;
import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.eclipse.sirius.components.interpreter.AQLInterpreter;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.view.ViewFactory;
import org.eclipse.sirius.components.view.diagram.DiagramDescription;
import org.eclipse.sirius.components.view.diagram.NodeTool;
import org.eclipse.syson.sysml.SysmlPackage;
import org.junit.jupiter.api.Test;

/**
 * Tests Behavior Component candidates and their PAB description.
 *
 * @author tbezierslafosse
 */
public class PABDiagramSemanticCandidatesServiceTests extends AbstractSemanticTests implements IDiagramTests {

    @Test
    public void getBehaviorComponentCandidatesWhenComponentIsCreatedShouldUseDedicatedNode() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();
        var component = mutations.createBehaviorPhysicalComponentPA(structure);
        var child = mutations.createBehaviorPhysicalComponentPA(component);
        var node = mutations.createNodePhysicalComponentPA(structure);
        assertThat(new PABDiagramSemanticCandidatesService().getBehaviorComponentCandidates(structure)).containsExactly(component, child);
        var provider = new PABViewDescriptionProvider();
        var diagram = (DiagramDescription) provider.getRepresentationDescriptionProvider().create(provider.getColorProvider(ViewFactory.eINSTANCE.createView()));
        var behavior = diagram.getNodeDescriptions().stream()
                .filter(description -> BehaviorComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME.equals(description.getName())).findFirst().orElseThrow();
        assertThat(behavior.getInsideLabel().getStyle().isItalic()).isFalse();
        assertThat(behavior.getConditionalStyles()).isEmpty();
        assertThat(behavior.getReusedChildNodeDescriptions()).contains(behavior);
        assertThat(behavior.getPalette().getNodeTools()).extracting(NodeTool::getName).doesNotContain("New Physical Actor");
        var newTool = diagram.getPalette().getNodeTools().stream().filter(tool -> "New Behavior Component".equals(tool.getName())).findFirst().orElseThrow();
        var createView = (org.eclipse.sirius.components.view.diagram.CreateView) newTool.getBody().getFirst().getChildren().getFirst().getChildren().getFirst();
        assertThat(createView.getElementDescription()).isSameAs(behavior);
        var interpreter = new AQLInterpreter(List.of(PABDiagramSemanticCandidatesService.class), List.of(), List.of(SysmlPackage.eINSTANCE));
        assertThat(interpreter.evaluateExpression(Map.of(VariableManager.SELF, structure), behavior.getSemanticCandidatesExpression()).asObjects().orElseThrow()).containsExactly(component, child);
    }

    @Test
    public void getDeployedBehaviorComponentCandidatesWhenComponentIsDeployedShouldUseDedicatedItalicNode() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();
        var host = mutations.createNodePhysicalComponentPA(structure);
        var otherHost = mutations.createNodePhysicalComponentPA(structure);
        var deployed = mutations.createDeployedBehaviorPhysicalComponentPA(host);
        mutations.createDeployedBehaviorPhysicalComponentPA(otherHost);
        assertThat(new PABDiagramSemanticCandidatesService().getDeployedBehaviorComponentCandidates(host)).containsExactly(deployed);
        assertThat(new PABDiagramSemanticCandidatesService().getDeployedBehaviorComponentCandidates(deployed)).isEmpty();
        var provider = new PABViewDescriptionProvider();
        var diagram = (DiagramDescription) provider.getRepresentationDescriptionProvider().create(provider.getColorProvider(ViewFactory.eINSTANCE.createView()));
        var description = diagram.getNodeDescriptions().getFirst().getChildrenDescriptions().getFirst();
        assertThat(description.getName()).isEqualTo("DeployedBehaviorComponentNodeDescription");
        assertThat(description.getInsideLabel().getStyle().isItalic()).isTrue();
        assertThat(((org.eclipse.sirius.components.view.diagram.RectangularNodeStyleDescription) description.getStyle()).getBorderRadius()).isEqualTo(8);
        var interpreter = new AQLInterpreter(List.of(PABDiagramSemanticCandidatesService.class, PAQueryService.class), List.of(), List.of(SysmlPackage.eINSTANCE));
        assertThat(interpreter.evaluateExpression(Map.of(VariableManager.SELF, host), description.getSemanticCandidatesExpression()).asObjects().orElseThrow()).containsExactly(deployed);
        var section = description.getPalette().getToolSections().getFirst();
        assertThat(section.getName()).isEqualTo("Behavior Component");
        assertThat(section.getNodeTools()).extracting(NodeTool::getName).containsExactly("New Behavior Component", "Deploy Behavior Component");
        for (var tool : section.getNodeTools()) {
            assertThat(interpreter.evaluateExpression(Map.of(VariableManager.SELF, deployed), tool.getPreconditionExpression()).asBoolean()).contains(true);
            assertThat(interpreter.evaluateExpression(Map.of(VariableManager.SELF, host), tool.getPreconditionExpression()).asBoolean()).contains(false);
        }
        var deployTool = description.getPalette().getNodeTools().stream().filter(tool -> "Deploy Behavior Component".equals(tool.getName())).findFirst().orElseThrow();
        assertThat(interpreter.evaluateExpression(Map.of(VariableManager.SELF, host), deployTool.getPreconditionExpression()).asBoolean()).contains(true);
        assertThat(interpreter.evaluateExpression(Map.of(VariableManager.SELF, deployed), deployTool.getPreconditionExpression()).asBoolean()).contains(false);
        var createView = (org.eclipse.sirius.components.view.diagram.CreateView) deployTool.getBody().getFirst().getChildren().getFirst().getChildren().getFirst();
        assertThat(createView.getElementDescription()).isSameAs(description);
        assertThat(createView.getParentViewExpression()).isEqualTo("aql:selectedNode");
    }

    @Test
    public void getFunctionCandidatesWhenFunctionsAreNestedShouldRespectAllocationAndHierarchy() {
        var mutations = new PAMutationService();
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var behavior = mutations.createBehaviorPhysicalComponentPA(structure);
        var actor = mutations.createNodePhysicalActorPA(structure);
        var function = mutations.createPhysicalFunctionPA(behavior);
        var child = mutations.createPhysicalFunctionPA(function);
        var grandchild = mutations.createPhysicalFunctionPA(child);
        var separatelyAllocated = new CommonCreationService().createFunction(function);
        new CommonDeletionService().deletePerformedActionUsage(behavior, separatelyAllocated);
        new CommonUpdateService().setPerformAction(actor, separatelyAllocated);
        var candidates = new PABDiagramSemanticCandidatesService();
        assertThat(candidates.getFunctionCandidates(behavior)).containsExactly(function);
        assertThat(candidates.getFunctionCandidates(function)).containsExactly(child);
        assertThat(candidates.getFunctionCandidates(child)).containsExactly(grandchild);
        assertThat(candidates.getFunctionCandidates(actor)).containsExactly(separatelyAllocated);
    }

}
