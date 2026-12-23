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

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.eclipse.capella.model.transverse.services.ArcadiaEngineeringPerspective;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.model.transverse.services.TypeQueryService;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.syson.model.services.aql.ModelQueryAQLService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.AllocationUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.Feature;
import org.eclipse.syson.sysml.InterfaceUsage;
import org.eclipse.syson.sysml.LiteralBoolean;
import org.eclipse.syson.sysml.Package;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.PortUsage;
import org.eclipse.syson.sysml.SysmlPackage;
import org.eclipse.syson.sysml.metamodel.helper.EMFUtils;

/**
 * Physical Architecture (PA) related query service. It is important to note that this service must retain its empty constructor and should not have constructors with parameters.
 *
 * @author tbezierslafosse
 */
public class PAQueryService {

    public static final String PAB_PHYSICAL_PORT = "_pabPhysicalPort";

    public static final String PAB_PHYSICAL_LINK = "_pabPhysicalLink";

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final TypeQueryService typeQueryService = new TypeQueryService();

    private final ModelQueryAQLService modelQueryService = new ModelQueryAQLService();

    /**
     * Checks whether a Node Physical Component, Physical Actor, or root Physical System can own a Physical Port.
     */
    public boolean canCreatePhysicalPort(Element component) {
        return this.getPhysicalStructurePackage(component)
                .filter(structure -> EcoreUtil.isAncestor(structure, component))
                .filter(structure -> this.commonQueryService.isNodeComponent(component) || this.commonQueryService.isRootSystem(component))
                .isPresent();
    }

    /**
     * Identifies temporary physical ports by their persisted product marker until Arcadia provides PhysicalPort. Unmarked Component Ports remain behavioral, independently of their owner and
     * connections.
     */
    public boolean isPhysicalPort(EObject element) {
        return element instanceof PortUsage port && this.commonQueryService.getFeatureReferenceExpression(port, PAB_PHYSICAL_PORT)
                .filter(LiteralBoolean.class::isInstance)
                .map(LiteralBoolean.class::cast)
                .map(LiteralBoolean::isValue)
                .orElse(false);
    }

    /**
     * Identifies Component Exchanges used as temporary Physical Links by their persisted marker.
     */
    public boolean isPhysicalLink(EObject element) {
        return element instanceof InterfaceUsage link && this.commonQueryService.isComponentExchange(link)
                && this.commonQueryService.getFeatureReferenceExpression(link, PAB_PHYSICAL_LINK)
                .filter(LiteralBoolean.class::isInstance)
                .map(LiteralBoolean.class::cast)
                .map(LiteralBoolean::isValue)
                .orElse(false);
    }

    /**
     * Accepts distinct Node owners in the same physical Structure, using marked ports or creating missing ports.
     */
    public boolean canCreatePhysicalLink(Feature source, Feature target) {
        var sourceOwner = this.getPhysicalLinkOwner(source);
        var targetOwner = this.getPhysicalLinkOwner(target);
        return sourceOwner.isPresent() && targetOwner.isPresent() && !sourceOwner.equals(targetOwner)
                && this.getPhysicalStructurePackage(sourceOwner.get()).equals(this.getPhysicalStructurePackage(targetOwner.get()));
    }

    private Optional<PartUsage> getPhysicalLinkOwner(Feature endpoint) {
        if (!(endpoint instanceof PartUsage) && !this.isPhysicalPort(endpoint)) {
            return Optional.empty();
        }
        return EMFUtils.getFirstAncestor(PartUsage.class, endpoint, null)
                .filter(this.commonQueryService::isNodeComponent)
                .filter(this::canCreatePhysicalPort);
    }

    /**
     * Checks PA exchange endpoints, their distinct owners, directions, and common physical Structure package.
     */
    public boolean canCreateComponentExchangePA(Feature source, Feature target) {
        var sourceComponent = this.getComponentExchangeOwner(source);
        var targetComponent = this.getComponentExchangeOwner(target);
        boolean validComponents = sourceComponent.isPresent() && targetComponent.isPresent() && !sourceComponent.equals(targetComponent);
        boolean validSource = !this.commonQueryService.isComponentPort(source) || !this.commonQueryService.isInFeature(source);
        boolean validTarget = !this.commonQueryService.isComponentPort(target) || !this.commonQueryService.isOutFeature(target);
        return validComponents && validSource && validTarget;
    }

    private Optional<PartUsage> getComponentExchangeOwner(Feature endpoint) {
        if (this.isPhysicalPort(endpoint)) {
            return Optional.empty();
        }
        Element owner = endpoint;
        if (endpoint instanceof PortUsage && this.commonQueryService.isComponentPort(endpoint)) {
            owner = endpoint.getOwner();
        }
        return Optional.ofNullable(owner)
                .filter(PartUsage.class::isInstance)
                .map(PartUsage.class::cast)
                .filter(component -> this.commonQueryService.isBehaviorComponent(component)
                        || this.commonQueryService.isRootSystem(component) || this.isNodePhysicalActor(component))
                .filter(component -> this.getPhysicalStructurePackage(component)
                        .filter(structure -> EcoreUtil.isAncestor(structure, component)).isPresent());
    }

    /**
     * Checks whether a Behavior Component, Physical Actor, or root Physical System can own a Component Port.
     */
    public boolean canCreateComponentPort(Element component) {
        return component instanceof PartUsage part && this.getComponentExchangeOwner(part).isPresent();
    }

    /**
     * Checks for the root System, a Node Component (including Actors), or a Behavior Component in a PA context.
     */
    public boolean isPhysicalComponent(EObject element) {
        return this.commonQueryService.isRootSystem(element) || this.commonQueryService.isNodeComponent(element)
                || this.commonQueryService.isBehaviorComponent(element);
    }

    /**
     * Checks the container kinds accepted when locating the owner of a PA Component Exchange.
     */
    public boolean canContainComponentExchange(EObject element) {
        return this.isPhysicalComponent(element) || this.commonQueryService.isStructurePackage(element);
    }

    /**
     * Checks whether a Behavior Component, Physical Actor, or root Physical System can allocate Physical Functions.
     */
    public boolean canAllocatePhysicalFunction(Element component) {
        return this.getPhysicalStructurePackage(component)
                .filter(structure -> EcoreUtil.isAncestor(structure, component))
                .filter(structure -> this.commonQueryService.isBehaviorComponent(component) || this.isNodePhysicalActor(component)
                        || this.commonQueryService.isRootSystem(component))
                .isPresent();
    }

    /**
     * Returns the unique allocating component of a physical function, if eligible for PAB.
     */
    public Optional<PartUsage> getPhysicalFunctionAllocatingComponent(ActionUsage function) {
        if (!this.commonQueryService.isFunction(function)) {
            return Optional.empty();
        }
        var components = Stream.of(CommonQueryService.ARCADIA_COMPONENT, CommonQueryService.ARCADIA_NODE_COMPONENT, CommonQueryService.ARCADIA_BEHAVIOR_COMPONENT)
                .flatMap(type -> this.typeQueryService.getElements(function, SysmlPackage.eINSTANCE.getPartUsage(), CommonQueryService.ARCADIA_PREFIX + type).stream())
                .filter(PartUsage.class::isInstance)
                .map(PartUsage.class::cast)
                .filter(component -> this.commonQueryService.getAllocatedFunctions(component).contains(function))
                .toList();
        return Optional.of(components)
                .filter(allocators -> allocators.size() == 1)
                .map(List::getFirst)
                .filter(this::canAllocatePhysicalFunction);
    }

    /**
     * Checks creation from an eligible component or a physical function, independently of its allocation.
     */
    public boolean canCreatePhysicalFunction(Element parent) {
        return this.commonQueryService.isFunction(parent) || this.canAllocatePhysicalFunction(parent);
    }

    /**
     * Returns component ancestors from nearest to farthest. At each step, the deploying host takes precedence over the semantic parent.
     * Stops at the end of the chain or on a cycle, without revealing intermediate components.
     */
    public List<PartUsage> getComponentAncestorsPA(PartUsage component) {
        var ancestors = new LinkedHashSet<PartUsage>();
        Element current = component;
        while (current instanceof PartUsage part && ancestors.add(part)) {
            current = this.getDeployingHost(part).<Element>map(host -> host).orElseGet(part::getOwner);
        }
        ancestors.remove(component);
        return List.copyOf(ancestors);
    }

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
                .filter(structure -> (this.commonQueryService.isNodeComponent(parent) && !this.commonQueryService.isComponentHumanActor(parent))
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
                .filter(structure -> this.commonQueryService.isNodeComponent(host) || this.commonQueryService.isBehaviorComponent(host))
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
        return this.getDeployments(component)
                .map(this.modelQueryService::getTargetAllocateEdge)
                .filter(PartUsage.class::isInstance)
                .map(PartUsage.class::cast)
                .findFirst();
    }

    public Stream<AllocationUsage> getDeployments(PartUsage component) {
        return this.modelQueryService.getAllReachableAllocateEdges(component).stream()
                .filter(allocation -> this.commonQueryService.checkType(allocation, CommonQueryService.ARCADIA_PREFIX + "Deployment"))
                .filter(allocation -> component.equals(this.modelQueryService.getSourceAllocateEdge(allocation)));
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
        return this.commonQueryService.isNodeComponent(actor)
                && this.commonQueryService.isComponentActor(actor)
                && actor.getOwnedMember().stream()
                .noneMatch(child -> this.commonQueryService.isNodeComponent(child) || this.commonQueryService.isBehaviorComponent(child));
    }

    /**
     * Checks for a Node Physical Actor, whether human or non-human.
     */
    public boolean isNodePhysicalActor(EObject eObject) {
        return this.commonQueryService.isNodeComponent(eObject) && this.commonQueryService.isComponentActor(eObject);
    }

}
