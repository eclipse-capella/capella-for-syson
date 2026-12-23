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
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.tests.diagrams.IDiagramTests;
import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.sirius.components.diagrams.Diagram;
import org.eclipse.sirius.components.diagrams.DiagramStyle;
import org.eclipse.sirius.components.diagrams.layoutdata.DiagramLayoutData;
import org.eclipse.sirius.components.interpreter.AQLInterpreter;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.view.ViewFactory;
import org.eclipse.sirius.components.view.diagram.DiagramDescription;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.SysmlPackage;
import org.junit.jupiter.api.Test;

/**
 * Tests physical component semantic candidates in the PAB diagram.
 *
 * @author tbezierslafosse
 */
public class PABDiagramSemanticCandidatesServiceTests extends AbstractSemanticTests implements IDiagramTests {

    private final PABDiagramSemanticCandidatesService candidatesService = new PABDiagramSemanticCandidatesService(new IIdentityService.NoOp() {
        @Override
        public String getId(Object object) {
            return ((Element) object).getElementId();
        }
    });

    @Test
    public void getPhysicalSystemCandidateShouldResolvePhysicalRootFromDiagramContexts() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var system = new CommonQueryService().getRootSystem(structure).orElseThrow();
        var component = new PAMutationService().createNodePhysicalComponentPA(structure);

        assertThat(this.candidatesService.getPhysicalSystemCandidate(structure)).isSameAs(system);
        assertThat(this.candidatesService.getPhysicalSystemCandidate(system)).isSameAs(system);
        assertThat(this.candidatesService.getPhysicalSystemCandidate(component)).isSameAs(system);
    }

    @Test
    public void getBehaviorComponentCandidatesShouldIncludeNestedComponentsAndExcludeNodes() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();
        var component = mutations.createBehaviorPhysicalComponentPA(structure);
        var child = mutations.createBehaviorPhysicalComponentPA(component);
        var node = mutations.createNodePhysicalComponentPA(structure);
        assertThat(this.candidatesService.getBehaviorComponentCandidates(structure, this.createDiagramContext(structure))).containsExactly(component, child);
        assertThat(this.candidatesService.getBehaviorComponentCandidates(component, this.createDiagramContext(structure))).containsExactly(component, child);
        assertThat(this.candidatesService.getBehaviorComponentCandidates(node, this.createDiagramContext(structure))).isEmpty();
    }

    @Test
    public void getBehaviorComponentCandidatesWhenDiagramContextIsNullShouldExcludeSiblingBranches() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();
        var branch = mutations.createBehaviorPhysicalComponentPA(structure);
        var child = mutations.createBehaviorPhysicalComponentPA(branch);
        mutations.createBehaviorPhysicalComponentPA(structure);

        assertThat(this.candidatesService.getBehaviorComponentCandidates(branch, null)).containsExactly(branch, child);
    }

    @Test
    public void getDeployedBehaviorComponentCandidatesShouldIncludeOnlyComponentsDeployedOnHost() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();
        var host = mutations.createNodePhysicalComponentPA(structure);
        var otherHost = mutations.createNodePhysicalComponentPA(structure);
        var deployed = mutations.createDeployedBehaviorPhysicalComponentPA(host);
        mutations.createDeployedBehaviorPhysicalComponentPA(otherHost);
        assertThat(this.candidatesService.getDeployedBehaviorComponentCandidates(host)).containsExactly(deployed);
        assertThat(this.candidatesService.getDeployedBehaviorComponentCandidates(deployed)).isEmpty();
    }

    @Test
    public void getPhysicalComponentCandidatesShouldIncludeSelfAndExcludeSiblingBranches() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();
        var branch = mutations.createNodePhysicalComponentPA(structure);
        var child = mutations.createNodePhysicalComponentPA(branch);
        var nested = mutations.createNodePhysicalComponentPA(child);
        var actor = mutations.createNodePhysicalActorPA(branch);
        var sibling = mutations.createNodePhysicalComponentPA(structure);
        var siblingChild = mutations.createNodePhysicalComponentPA(sibling);
        var service = this.candidatesService;

        assertThat(service.getPhysicalComponentCandidates(structure, this.createDiagramContext(structure))).containsExactly(branch, child, nested, actor, sibling, siblingChild);
        assertThat(service.getPhysicalComponentCandidates(branch, this.createDiagramContext(structure))).containsExactly(branch, child, nested, actor);
        assertThat(service.getPhysicalComponentCandidates(branch, null)).containsExactly(branch, child, nested, actor);
    }

    @Test
    public void getBehaviorComponentCandidatesShouldExcludeSiblingAndDeployedComponents() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();
        var branch = mutations.createBehaviorPhysicalComponentPA(structure);
        var child = mutations.createBehaviorPhysicalComponentPA(branch);
        mutations.createBehaviorPhysicalComponentPA(structure);
        var host = mutations.createNodePhysicalComponentPA(structure);
        mutations.deployBehaviorComponents(host, List.of(child));
        var service = this.candidatesService;

        assertThat(service.getBehaviorComponentCandidates(branch, this.createDiagramContext(structure))).containsExactly(branch);
        assertThat(service.getBehaviorComponentCandidates(child, this.createDiagramContext(structure))).isEmpty();
    }

    @Test
    public void getPhysicalComponentCandidatesWhenSelfIsDiagramTargetShouldIncludeOtherBranches() {
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var mutations = new PAMutationService();
        var node = mutations.createNodePhysicalComponentPA(structure);
        var sibling = mutations.createNodePhysicalComponentPA(structure);
        var behavior = mutations.createBehaviorPhysicalComponentPA(structure);
        var deployed = mutations.createDeployedBehaviorPhysicalComponentPA(sibling);
        var context = this.createDiagramContext(node);
        var provider = new PABViewDescriptionProvider();
        var diagram = (DiagramDescription) provider.getRepresentationDescriptionProvider().create(provider.getColorProvider(ViewFactory.eINSTANCE.createView()));
        var interpreter = new AQLInterpreter(List.of(), List.of(this.candidatesService), List.of(SysmlPackage.eINSTANCE));
        var variables = Map.of(RepresentationVariables.SELF.name(), node, DiagramContext.DIAGRAM_CONTEXT, context);

        assertThat(interpreter.evaluateExpression(variables, diagram.getNodeDescriptions().getFirst().getSemanticCandidatesExpression())
                .asObjects().orElseThrow()).containsExactly(node, sibling);
        var behaviorDescription = diagram.getNodeDescriptions().stream()
                .filter(description -> BehaviorComponentNodeDescriptionProvider.NODE_DESCRIPTION_NAME.equals(description.getName())).findFirst().orElseThrow();
        assertThat(interpreter.evaluateExpression(variables, behaviorDescription.getSemanticCandidatesExpression())
                .asObjects().orElseThrow()).containsExactly(behavior, deployed);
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
        var candidates = this.candidatesService;
        assertThat(candidates.getFunctionCandidates(behavior)).containsExactly(function);
        assertThat(candidates.getFunctionCandidates(function)).containsExactly(child);
        assertThat(candidates.getFunctionCandidates(child)).containsExactly(grandchild);
        assertThat(candidates.getFunctionCandidates(actor)).containsExactly(separatelyAllocated);
    }

    @Test
    public void getBehaviorComponentCandidatesWhenSemanticParentIsDeployedShouldFollowHostPlacement() {
        var mutations = new PAMutationService();
        var structure = this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement();
        var host = mutations.createNodePhysicalComponentPA(structure);
        var behavior = mutations.createDeployedBehaviorPhysicalComponentPA(host);
        var child = mutations.createBehaviorPhysicalComponentPA(behavior);

        assertThat(this.candidatesService.getBehaviorComponentCandidates(host, null)).containsExactly(child);
        assertThat(this.candidatesService.getBehaviorComponentCandidates(behavior, null)).containsExactly(child);
        assertThat(this.candidatesService.getDeployedBehaviorComponentCandidates(host)).containsExactly(behavior);
    }

    private DiagramContext createDiagramContext(Element target) {
        return new DiagramContext(Diagram.newDiagram("diagram")
                .targetObjectId(target.getElementId())
                .descriptionId("pab-description")
                .nodes(List.of())
                .edges(List.of())
                .style(DiagramStyle.newDiagramStyle().build())
                .layoutData(new DiagramLayoutData(Map.of(), Map.of(), Map.of(), false))
                .build());
    }
}
