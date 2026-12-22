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

package org.eclipse.capella.diagram.pab.view.services;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.InterfaceUsage;
import org.eclipse.syson.sysml.PartUsage;

/**
 * Semantic candidates services of the PAB diagram.
 *
 * @author tbezierslafosse
 */
public class PABDiagramSemanticCandidatesService {

    private final IIdentityService identityService;

    private final PAQueryService paQueryService = new PAQueryService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    public PABDiagramSemanticCandidatesService(IIdentityService identityService) {
        this.identityService = Objects.requireNonNull(identityService);
    }

    public Optional<PartUsage> getPhysicalSystemCandidate(Element self) {
        return this.paQueryService.getPhysicalStructurePackage(self)
                .flatMap(this.commonQueryService::getRootSystem);
    }

    public List<InterfaceUsage> getPhysicalLinkCandidates(Element self) {
        return this.commonQueryService.getComponentExchanges(self).stream()
                .filter(this.paQueryService::isPhysicalLink)
                .toList();
    }

    public List<InterfaceUsage> getComponentExchangeCandidates(Element self) {
        return this.commonQueryService.getComponentExchanges(self).stream()
                .filter(exchange -> !this.paQueryService.isPhysicalLink(exchange))
                .toList();
    }

    public List<ActionUsage> getFunctionCandidates(Element self) {
        List<ActionUsage> result = List.of();
        if (self instanceof PartUsage component && this.paQueryService.canAllocatePhysicalFunction(component)) {
            // Sub-functions retain their allocation, but appear under their parent when both share the same allocator.
            // Exclude them here to avoid displaying them again directly inside the component.
            result = this.commonQueryService.getAllocatedFunctions(component).stream()
                    .filter(function -> this.commonQueryService.getParentFunction(function)
                            .flatMap(this.paQueryService::getPhysicalFunctionAllocatingComponent)
                            .filter(component::equals).isEmpty())
                    .toList();
        } else if (self instanceof ActionUsage function) {
            var allocatingComponent = this.paQueryService.getPhysicalFunctionAllocatingComponent(function);
            if (allocatingComponent.isPresent()) {
                result = this.commonQueryService.getSubFunctions(function).stream()
                        .filter(child -> this.paQueryService.getPhysicalFunctionAllocatingComponent(child).equals(allocatingComponent))
                        .toList();
            }
        }
        return result;
    }

    /**
     * Returns the Behavior components deployed on the selected host.
     */
    public List<PartUsage> getDeployedBehaviorComponentCandidates(PartUsage host) {
        return this.paQueryService.getDeployedComponents(host).stream()
                .filter(this.commonQueryService::isBehaviorComponent)
                .toList();
    }

    /**
     * Returns all Behavior Components in the model resource when {@code self} identifies the diagram target, including deployed components.
     * Otherwise, returns the non-deployed Behavior Components among {@code self} and its semantic descendants, without searching sibling branches.
     * Within a node, deployed Behavior Components are excluded from the regular description;
     * {@link #getDeployedBehaviorComponentCandidates(PartUsage)} supplies them separately for their host.
     *
     * @param self
     *         the semantic element defining the subtree to search, included if it is an eligible Behavior Component
     * @param diagramContext
     *         the diagram context whose semantic target identifies diagram-level evaluation, following the OAIB convention
     * @return the matching Behavior Components
     */
    public List<PartUsage> getBehaviorComponentCandidates(Element self, DiagramContext diagramContext) {
        if (this.isDiagramTarget(self, diagramContext)) {
            return this.commonQueryService.getBehaviorComponents(self);
        }
        return this.paQueryService.getPhysicalStructurePackage(self)
                .map(structure -> Stream.concat(Stream.of(self),
                                this.commonQueryService.getDescendants(self, this.commonQueryService::isBehaviorComponent).stream())
                        .filter(this.commonQueryService::isBehaviorComponent)
                        .map(PartUsage.class::cast)
                        .filter(component -> EcoreUtil.isAncestor(structure, component))
                        .filter(component -> this.paQueryService.getDeployingHost(component).isEmpty())
                        .toList())
                .orElse(List.of());
    }

    /**
     * Returns all Node Physical Components and Node Physical Actors in the model resource when {@code self} identifies the diagram target.
     * Otherwise, returns only matching components among {@code self} and its semantic descendants. Both deployed and non-deployed Nodes are eligible.
     *
     * @param self
     *         the semantic element defining the subtree to search, included if it is a Node Physical Component or Actor
     * @param diagramContext
     *         the diagram context whose semantic target identifies diagram-level evaluation, following the OAIB convention
     * @return the matching Node Physical Components and Actors
     */
    public List<PartUsage> getPhysicalComponentCandidates(Element self, DiagramContext diagramContext) {
        if (diagramContext != null && this.isDiagramTarget(self, diagramContext)) {
            return this.commonQueryService.getNodeComponents(self);
        }
        return this.paQueryService.getPhysicalStructurePackage(self)
                .map(structure -> Stream.concat(Stream.of(self), this.commonQueryService.getDescendants(self, this.commonQueryService::isNodeComponent).stream())
                        .filter(this.commonQueryService::isNodeComponent)
                        .map(PartUsage.class::cast)
                        .filter(component -> EcoreUtil.isAncestor(structure, component))
                        .toList())
                .orElse(List.of());
    }

    private boolean isDiagramTarget(Element self, DiagramContext diagramContext) {
        return Objects.equals(this.identityService.getId(self), diagramContext.diagram().getTargetObjectId());
    }
}
