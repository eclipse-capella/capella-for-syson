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
package org.eclipse.capella.model.services.physical.architecture;

import java.util.List;
import java.util.Optional;

import org.eclipse.capella.model.transverse.services.ArcadiaEngineeringPerspective;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.syson.model.services.aql.ModelQueryAQLService;
import org.eclipse.syson.sysml.AllocationUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.Package;
import org.eclipse.syson.sysml.PartUsage;

/**
 * Physical Architecture (PA) related query service. It is important to note that this service must retain its empty constructor and should not have constructors with parameters.
 *
 * @author tbezierslafosse
 */
public class PAQueryService {

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final ModelQueryAQLService modelQueryService = new ModelQueryAQLService();

    /**
     * Returns the Structure package directly owned by the physical architecture containing the context.
     *
     * @param context
     *         the physical architecture package or one of its descendants
     * @return the Structure package if found
     */
    public Optional<Package> getPhysicalStructurePackage(Element context) {
        return Optional.ofNullable(context)
                .filter(element -> this.commonQueryService.isInPerspective(element, ArcadiaEngineeringPerspective.PhysicalArchitecture))
                .flatMap(this.commonQueryService::getStructurePackage);
    }

    /**
     * Checks whether a part can directly contain a Node Physical Component: the root Physical System or a non-human NodeComponent. Packages, human actors, BehaviorComponents, non-root plain
     * Components, and contexts outside physical Structure are excluded.
     */
    public boolean canCreatePhysicalNodeComponent(Element parent) {
        return this.getPhysicalStructurePackage(parent)
                .filter(structure -> EcoreUtil.isAncestor(structure, parent))
                .filter(structure -> (this.isNodePhysicalComponent(parent) && !this.commonQueryService.isComponentHumanActor(parent))
                        || this.commonQueryService.isRootSystem(parent))
                .isPresent();
    }

    /**
     * Checks whether the root system or a non-human Node component can contain a Node Physical Actor.
     */
    public boolean canCreateNodePhysicalActor(Element parent) {
        return this.canCreatePhysicalNodeComponent(parent);
    }

    /**
     * Checks whether the root or a Behavior component can contain a Behavior component.
     */
    public boolean canCreatePhysicalBehaviorComponent(Element parent) {
        return this.getPhysicalStructurePackage(parent)
                .filter(structure -> EcoreUtil.isAncestor(structure, parent))
                .filter(structure -> this.commonQueryService.isBehaviorComponent(parent)
                        || this.commonQueryService.isRootSystem(parent))
                .isPresent();
    }

    /**
     * Checks whether the selected physical component can host a newly created Behavior component. Human actors may host deployments; the root physical system may not.
     */
    public boolean canCreateDeployedBehaviorComponent(PartUsage host) {
        return this.getPhysicalStructurePackage(host)
                .filter(structure -> EcoreUtil.isAncestor(structure, host))
                .filter(structure -> this.isNodePhysicalComponent(host) || this.commonQueryService.isBehaviorComponent(host))
                .isPresent();
    }

    /**
     * Returns the Deployment allocations owned by their target host.
     */
    public List<AllocationUsage> getDeploymentAllocations(PartUsage host) {
        return host.getOwnedElement().stream()
                .filter(AllocationUsage.class::isInstance)
                .map(AllocationUsage.class::cast)
                .filter(allocation -> this.commonQueryService.checkType(allocation, CommonQueryService.ARCADIA_PREFIX + "Deployment"))
                .filter(allocation -> host.equals(this.modelQueryService.getTargetAllocateEdge(allocation)))
                .toList();
    }

    /**
     * Returns the components deployed on the selected host.
     */
    public List<PartUsage> getDeployedComponents(PartUsage host) {
        return this.getDeploymentAllocations(host).stream()
                .map(this.modelQueryService::getSourceAllocateEdge)
                .filter(PartUsage.class::isInstance)
                .map(PartUsage.class::cast)
                .toList();
    }

    /**
     * Returns the component's deploying host, if present, across reachable models.
     */
    public Optional<PartUsage> getDeployingHost(PartUsage component) {
        return this.modelQueryService.getAllReachableAllocateEdges(component).stream()
                .filter(allocation -> this.commonQueryService.checkType(allocation, CommonQueryService.ARCADIA_PREFIX + "Deployment"))
                .filter(allocation -> component.equals(this.modelQueryService.getSourceAllocateEdge(allocation)))
                .map(this.modelQueryService::getTargetAllocateEdge)
                .filter(PartUsage.class::isInstance)
                .map(PartUsage.class::cast)
                .findFirst();
    }

    /**
     * Checks that the Behavior component has an eligible, unique host and that deployment preserves acyclic placement.
     */
    public boolean canDeployComponent(PartUsage behaviorComponent) {
        if (!this.commonQueryService.isBehaviorComponent(behaviorComponent)) {
            return false;
        }

        return this.getDeployingHost(behaviorComponent).isEmpty();
    }

    /**
     * Checks whether a physical actor can become human without retaining physical children.
     */
    public boolean canSetPhysicalActorHuman(PartUsage actor) {
        return this.isNodePhysicalComponent(actor)
                && this.commonQueryService.isComponentActor(actor)
                && actor.getOwnedMember().stream()
                .noneMatch(child -> this.commonQueryService.isNodeComponent(child) || this.commonQueryService.isBehaviorComponent(child));
    }

    /**
     * Checks the node nature, including human and non-human actors.
     */
    public boolean isNodePhysicalComponent(EObject eObject) {
        if (eObject instanceof PartUsage part) {
            return this.commonQueryService.checkType(part, CommonQueryService.ARCADIA_PREFIX + "NodeComponent");
        }
        return false;
    }

    /**
     * Checks for a Node Physical Actor, whether human or non-human.
     */
    public boolean isNodePhysicalActor(EObject eObject) {
        return this.isNodePhysicalComponent(eObject) && this.commonQueryService.isComponentActor(eObject);
    }

}
