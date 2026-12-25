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

import static org.eclipse.capella.model.transverse.services.CommonNamingService.COMPONENT_EXCHANGE_DEFAULT_DECLAREDNAME_PREFIX;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_BEHAVIOR_COMPONENT;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_COMPONENT;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_IS_ACTOR;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_PREFIX;

import java.util.List;
import java.util.Optional;

import org.eclipse.capella.model.transverse.services.ArcadiaLibraryServices;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.capella.model.transverse.services.CommonNamingService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.syson.model.services.aql.ModelQueryAQLService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.EndFeatureMembership;
import org.eclipse.syson.sysml.Feature;
import org.eclipse.syson.sysml.FeatureDirectionKind;
import org.eclipse.syson.sysml.InterfaceUsage;
import org.eclipse.syson.sysml.Package;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.PortUsage;
import org.eclipse.syson.sysml.SysmlFactory;
import org.eclipse.syson.sysml.SysmlPackage;
import org.eclipse.syson.sysml.metamodel.services.MetamodelMutationElementService;

/**
 * Physical Architecture (PA) related mutation service. It is important to note that this service must retain its empty constructor and should not have constructors with parameters.
 *
 * @author frouene
 */
public class PAMutationService {

    private final ModelQueryAQLService modelQueryService = new ModelQueryAQLService();

    private final PAQueryService paQueryService = new PAQueryService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final CommonNamingService commonNamingService = new CommonNamingService();

    private final CommonCreationService commonCreationService = new CommonCreationService();

    private final CommonDeletionService deletionService = new CommonDeletionService();

    private final ArcadiaLibraryServices arcadiaLibraryServices = new ArcadiaLibraryServices();

    private final MetamodelMutationElementService metamodelMutationElementService = new MetamodelMutationElementService();

    /**
     * Creates a marked Component Port as a temporary Physical Port.
     * The marker must be migrated when native Physical Ports become available.
     */
    public PortUsage createPhysicalPortPA(PartUsage component) {
        if (!this.paQueryService.canCreatePhysicalPort(component)) {
            return null;
        }
        var port = this.commonCreationService.createComponentPort(component, FeatureDirectionKind.INOUT);
        this.addPhysicalMarker(port, PAQueryService.PAB_PHYSICAL_PORT);
        return port;
    }

    /**
     * Creates a marked Component Exchange as a temporary Physical Link, with missing physical ports.
     */
    public InterfaceUsage createPhysicalLinkPA(Feature source, Feature target) {
        if (this.paQueryService.canCreatePhysicalLink(source, target)) {
            var parent = this.commonQueryService.findClosestCommonAncestor(source, target, this.paQueryService::canContainComponentExchange);
            if (parent.isPresent()) {
                var sourcePort = this.getOrCreatePhysicalPort(source);
                var targetPort = this.getOrCreatePhysicalPort(target);
                var link = this.metamodelMutationElementService.createInterfaceUsage(sourcePort, targetPort, source, target, parent.get());
                this.metamodelMutationElementService.initialize(link);
                this.arcadiaLibraryServices.typeWithArcadiaComponentExchange(link);
                this.commonNamingService.setElementDefaultDeclaredName(link, "PL ");
                this.addPhysicalMarker(link, PAQueryService.PAB_PHYSICAL_LINK);
                return link;
            }
        }
        return null;
    }

    private void addPhysicalMarker(Feature element, String name) {
        var marker = SysmlFactory.eINSTANCE.createAttributeUsage();
        this.metamodelMutationElementService.addChildInParent(element, marker);
        marker.setDeclaredName(name);
        var value = SysmlFactory.eINSTANCE.createFeatureValue();
        marker.getOwnedRelationship().add(value);
        var literal = SysmlFactory.eINSTANCE.createLiteralBoolean();
        literal.setValue(true);
        value.getOwnedRelatedElement().add(literal);
    }

    /**
     * Creates a PA Component Exchange and any missing OUT/IN ports. Invalid endpoints leave the model unchanged.
     */
    public InterfaceUsage createComponentExchangePA(Feature source, Feature target) {
        if (this.paQueryService.canCreateComponentExchangePA(source, target)) {
            var parent = this.commonQueryService.findClosestCommonAncestor(source, target,
                    this.paQueryService::canContainComponentExchange);
            if (parent.isPresent()) {
                var sourcePort = this.getOrCreateComponentPort(source, FeatureDirectionKind.OUT);
                var targetPort = this.getOrCreateComponentPort(target, FeatureDirectionKind.IN);
                var componentExchange = this.metamodelMutationElementService.createInterfaceUsage(sourcePort, targetPort, source, target, parent.get());
                this.metamodelMutationElementService.initialize(componentExchange);
                this.arcadiaLibraryServices.typeWithArcadiaComponentExchange(componentExchange);
                this.commonNamingService.setElementDefaultDeclaredName(componentExchange, COMPONENT_EXCHANGE_DEFAULT_DECLAREDNAME_PREFIX);
                return componentExchange;
            }
        }
        return null;
    }

    private PortUsage getOrCreatePhysicalPort(Feature endpoint) {
        if (endpoint instanceof PartUsage component) {
            return this.createPhysicalPortPA(component);
        }
        return (PortUsage) endpoint;
    }

    private PortUsage getOrCreateComponentPort(Feature feature, FeatureDirectionKind direction) {
        if (feature instanceof PartUsage component) {
            return this.commonCreationService.createComponentPort(component, direction);
        }
        return (PortUsage) feature;
    }

    /**
     * Creates a physical function and inherits its parent's allocation when available. Returns null without mutation for an invalid context.
     */
    public ActionUsage createPhysicalFunctionPA(Element parent) {
        if (!this.paQueryService.canCreatePhysicalFunction(parent)) {
            return null;
        }
        Optional<PartUsage> component;
        if (parent instanceof ActionUsage function && this.commonQueryService.isFunction(function)) {
            component = this.paQueryService.getPhysicalFunctionAllocatingComponent(function);
        } else {
            component = Optional.of((PartUsage) parent);
        }

        var function = commonCreationService.createFunction(parent);
        if (function != null) {
            component.filter(allocatingComponent -> !this.commonQueryService.getAllocatedFunctions(allocatingComponent).contains(function))
                    .ifPresent(allocatingComponent -> new CommonUpdateService()
                            .setAllocatingComponent(function, allocatingComponent));
        }
        return function;
    }

    /**
     * Creates a Node Physical Component in the selected component or in the physical system.
     *
     * @param parent
     *         the selected semantic element
     * @return the newly created Node Physical Component
     * @throws IllegalStateException
     *         if the physical system or its Structure package is missing
     */
    public PartUsage createNodePhysicalComponentPA(Element parent) {
        Element targetContainer = parent;
        if (!this.paQueryService.canCreatePhysicalNodeComponent(parent)) {
            var structurePackage = this.paQueryService.getPhysicalStructurePackage(parent)
                    .orElseThrow(() -> new IllegalStateException("The physical architecture Structure package is missing"));
            targetContainer = this.commonQueryService.getRootSystem(structurePackage)
                    .orElseThrow(() -> new IllegalStateException("The physical system is missing from the Structure package"));
        }
        var component = SysmlFactory.eINSTANCE.createPartUsage();
        this.metamodelMutationElementService.addChildInParent(targetContainer, component);
        this.metamodelMutationElementService.initialize(component);
        this.arcadiaLibraryServices.typeWithArcadiaNodeComponent(component);
        this.commonNamingService.setElementDefaultDeclaredName(component, "PC");
        return component;
    }

    /**
     * Creates a non-human Node Physical Actor in the selected valid component, or in the physical Structure package.
     *
     * @param parent
     *         the diagram context or selected component
     * @return the new Node Physical Actor
     * @throws IllegalStateException
     *         if the physical Structure package is missing
     */
    public PartUsage createNodePhysicalActorPA(Element parent) {
        Element targetContainer = parent;
        if (!this.paQueryService.canCreateNodePhysicalActor(parent)) {
            targetContainer = this.paQueryService.getPhysicalStructurePackage(parent)
                    .orElseThrow(() -> new IllegalStateException("The physical architecture Structure package is missing"));
        }
        var actor = SysmlFactory.eINSTANCE.createPartUsage();
        this.metamodelMutationElementService.addChildInParent(targetContainer, actor);
        this.metamodelMutationElementService.initialize(actor);
        this.arcadiaLibraryServices.typeWithArcadiaNodeComponent(actor);
        new CommonUpdateService().setBooleanAttribute(actor, ARCADIA_PREFIX + ARCADIA_COMPONENT,
                ARCADIA_IS_ACTOR, true);
        this.commonNamingService.setElementDefaultDeclaredName(actor, "PA");
        return actor;
    }

    /**
     * Creates a Behavior component in a valid parent, or in the root system from a Structure package.
     *
     * @param parent
     *         the creation context
     * @return the new component, or null when the selected parent is invalid
     */
    public PartUsage createBehaviorPhysicalComponentPA(Element parent) {
        Element targetContainer = parent;
        if (parent instanceof Package) {
            var structure = this.paQueryService.getPhysicalStructurePackage(parent)
                    .filter(pkg -> EcoreUtil.isAncestor(pkg, parent))
                    .orElseThrow(() -> new IllegalStateException("The physical Structure package is missing"));
            targetContainer = this.commonQueryService.getRootSystem(structure).orElseThrow();
        }
        if (!this.paQueryService.canCreatePhysicalBehaviorComponent(targetContainer)) {
            return null;
        }
        var component = SysmlFactory.eINSTANCE.createPartUsage();
        this.metamodelMutationElementService.addChildInParent(targetContainer, component);
        this.metamodelMutationElementService.initialize(component);
        this.arcadiaLibraryServices.typeWithLibrary(component, ARCADIA_PREFIX + ARCADIA_BEHAVIOR_COMPONENT,
                SysmlPackage.eINSTANCE.getPartDefinition());
        this.commonNamingService.setElementDefaultDeclaredName(component, "PC");
        return component;
    }

    /**
     * Creates a Behavior component in the root system and deploys it on the selected host.
     *
     * @param host
     *         the component hosting the deployment
     * @return the new component, or null when the host is invalid
     */
    public PartUsage createDeployedBehaviorPhysicalComponentPA(PartUsage host) {
        if (!this.paQueryService.canCreateDeployedBehaviorComponent(host)) {
            return null;
        }
        var structure = this.paQueryService.getPhysicalStructurePackage(host).orElseThrow();
        var root = this.commonQueryService.getRootSystem(structure).orElseThrow();
        var component = this.createBehaviorPhysicalComponentPA(root);
        this.deployBehaviorComponents(host, List.of(component));
        return component;
    }

    /**
     * Deploys the selected Behavior components after validating the entire list, without changing containment.
     *
     * @return true when all components can be deployed, false without mutation otherwise
     */
    public boolean deployBehaviorComponents(PartUsage host, List<PartUsage> components) {
        if (!components.stream().allMatch(this.paQueryService::canDeployComponent)) {
            return false;
        }

        for (var component : components.stream().distinct().toList()) {
            if (this.paQueryService.getDeployingHost(component).isEmpty()) {
                var allocation = this.metamodelMutationElementService.createAllocateEdge(component, host);
                host.getOwnedRelationship().add(allocation.getOwningRelationship());
                this.metamodelMutationElementService.initialize(allocation);
                this.arcadiaLibraryServices.typeWithLibrary(allocation, ARCADIA_PREFIX + "Deployment", SysmlPackage.eINSTANCE.getAllocationDefinition());
            }
        }
        return true;
    }

    /**
     * Moves an existing Behavior deployment to another host without changing the component's semantic owner.
     */
    public boolean setDeployingHost(PartUsage behavior, PartUsage host) {
        var deployment = this.paQueryService.getDeployments(behavior)
                .filter(allocation -> allocation.getOwner() == this.modelQueryService.getTargetAllocateEdge(allocation))
                .findFirst();
        boolean validHost = this.paQueryService.canCreateDeployedBehaviorComponent(host)
                && this.paQueryService.getPhysicalStructurePackage(behavior).filter(structure -> EcoreUtil.isAncestor(structure, host)).isPresent();
        boolean createsCycle = behavior == host || this.paQueryService.getComponentAncestorsPA(host).contains(behavior);
        if (deployment.isEmpty() || !this.commonQueryService.isBehaviorComponent(behavior) || !validHost || createsCycle) {
            return false;
        }
        var allocation = deployment.get();
        var ends = allocation.getOwnedFeatureMembership().stream().filter(EndFeatureMembership.class::isInstance).toList();
        ends.getLast().getOwnedMemberFeature().getOwnedReferenceSubsetting().setReferencedFeature(host);
        host.getOwnedRelationship().add(allocation.getOwningRelationship());
        return true;
    }

    /**
     * Removes only the selected components' Deployment allocations from the host.
     */
    public void removeDeployedComponents(PartUsage host, List<PartUsage> components) {
        this.paQueryService.getDeploymentAllocations(host).stream()
                .filter(allocation -> components.contains(modelQueryService.getSourceAllocateEdge(allocation)))
                .forEach(deletionService::delete);
    }

}
