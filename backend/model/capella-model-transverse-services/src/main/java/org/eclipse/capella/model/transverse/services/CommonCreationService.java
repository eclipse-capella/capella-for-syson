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
package org.eclipse.capella.model.transverse.services;

import static org.eclipse.capella.model.transverse.services.CommonNamingService.ACTOR_DEFAULT_DECLAREDNAME_PREFIX;
import static org.eclipse.capella.model.transverse.services.CommonNamingService.CAPABILITY_DEFAULT_DECLAREDNAME_PREFIX;
import static org.eclipse.capella.model.transverse.services.CommonNamingService.COMPONENT_DEFAULT_DECLAREDNAME_PREFIX;
import static org.eclipse.capella.model.transverse.services.CommonNamingService.COMPONENT_EXCHANGE_DEFAULT_DECLAREDNAME_PREFIX;
import static org.eclipse.capella.model.transverse.services.CommonNamingService.COMPONENT_PORT_DEFAULT_DECLAREDNAME_PREFIX;
import static org.eclipse.capella.model.transverse.services.CommonNamingService.FUNCTIONAL_EXCHANGE_DEFAULT_DECLAREDNAME_PREFIX;
import static org.eclipse.capella.model.transverse.services.CommonNamingService.FUNCTION_DEFAULT_DECLAREDNAME_PREFIX;
import static org.eclipse.capella.model.transverse.services.CommonNamingService.MISSION_DEFAULT_DECLAREDNAME_PREFIX;
import static org.eclipse.capella.model.transverse.services.CommonNamingService.PACKAGE_DEFAULT_DECLAREDNAME_PREFIX;
import static org.eclipse.capella.model.transverse.services.CommonNamingService.REQUIREMENT_DEFAULT_DECLAREDNAME_PREFIX;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_COMPONENT;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_EXCHANGE_ALLOCATION;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_EXCHANGE_ITEM;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_FUNCTIONAL_CHAIN;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_INVOLVED_COMPONENTS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_INVOLVED_FUNCTIONAL_EXCHANGES;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_INVOLVED_FUNCTIONS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_IS_ACTOR;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_MISSION;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_PREFIX;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_REFERENCED_FUNCTIONAL_CHAINS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.PATH_SEPARATOR;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.syson.model.services.aql.ModelQueryAQLService;
import org.eclipse.syson.services.UtilService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.AllocationUsage;
import org.eclipse.syson.sysml.AssertConstraintUsage;
import org.eclipse.syson.sysml.BindingConnectorAsUsage;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.Expression;
import org.eclipse.syson.sysml.Feature;
import org.eclipse.syson.sysml.FeatureDirectionKind;
import org.eclipse.syson.sysml.FlowUsage;
import org.eclipse.syson.sysml.InterfaceUsage;
import org.eclipse.syson.sysml.ItemUsage;
import org.eclipse.syson.sysml.Namespace;
import org.eclipse.syson.sysml.OccurrenceUsage;
import org.eclipse.syson.sysml.Package;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.PerformActionUsage;
import org.eclipse.syson.sysml.PortUsage;
import org.eclipse.syson.sysml.RequirementUsage;
import org.eclipse.syson.sysml.SysmlFactory;
import org.eclipse.syson.sysml.SysmlPackage;
import org.eclipse.syson.sysml.Usage;
import org.eclipse.syson.sysml.metamodel.helper.EMFUtils;
import org.eclipse.syson.sysml.metamodel.services.MetamodelMutationElementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common semantic element creation service.
 *
 * @author gdaniel
 */
public class CommonCreationService {

    private final CommonQueryService commonQueryService;

    private final CommonUpdateService commonUpdateService;

    private final ArcadiaLibraryServices arcadiaLibraryServices;

    private final MetamodelMutationElementService metamodelMutationElementService;

    private final CommonNamingService commonNamingService;

    private final UtilService utilService;

    private final Logger logger = LoggerFactory.getLogger(CommonCreationService.class);

    public CommonCreationService() {
        this.commonQueryService = new CommonQueryService();
        this.commonUpdateService = new CommonUpdateService();
        this.arcadiaLibraryServices = new ArcadiaLibraryServices();
        this.metamodelMutationElementService = new MetamodelMutationElementService();
        this.commonNamingService = new CommonNamingService();
        this.utilService = new UtilService();
    }

    public Feature createCapabilityGeneralization(Usage sourceCapability, Usage targetCapability) {
        if (this.commonQueryService.getGeneralizationReferenceValue(sourceCapability).contains(targetCapability)) {
            return sourceCapability;
        }
        var generalization = SysmlFactory.eINSTANCE.createSubsetting();
        sourceCapability.getOwnedRelationship().add(generalization);
        generalization.setSubsettingFeature(sourceCapability);
        generalization.setSubsettedFeature(targetCapability);
        this.metamodelMutationElementService.initialize(generalization);
        return sourceCapability;
    }

    public Usage createCapabilityInvolvement(Usage capability, PartUsage component) {
        if (!this.commonQueryService.canCreateCapabilityInvolvement(capability, component)) {
            return capability;
        }
        return this.commonUpdateService.setArcadiaReferenceFeature(capability, this.commonQueryService.getArcadiaType(capability).orElseThrow(),
                ARCADIA_INVOLVED_COMPONENTS, component, SysmlPackage.eINSTANCE.getPartUsage().getName());
    }

    public ItemUsage createNewExchangeItem(Element parent) {
        ItemUsage itemUsage = SysmlFactory.eINSTANCE.createItemUsage();
        this.metamodelMutationElementService.addChildInParent(parent, itemUsage);
        this.arcadiaLibraryServices.typeWithExchangeItem(itemUsage);
        this.metamodelMutationElementService.initialize(itemUsage);
        this.commonNamingService.setElementDefaultDeclaredName(itemUsage, ARCADIA_EXCHANGE_ITEM);

        return itemUsage;
    }

    public RequirementUsage createRequirement(Element parent) {
        RequirementUsage requirementUsage = null;
        Optional<Package> optionalRequirementsPackage = this.commonQueryService.getRequirementsPackage(parent);
        if (optionalRequirementsPackage.isPresent()) {
            requirementUsage = SysmlFactory.eINSTANCE.createRequirementUsage();

            this.metamodelMutationElementService.addChildInParent(optionalRequirementsPackage.get(), requirementUsage);
            this.metamodelMutationElementService.initialize(requirementUsage);
            // Use native SysML v2 RequirementUsage without Arcadia typing

            this.commonNamingService.setElementDefaultDeclaredName(requirementUsage, REQUIREMENT_DEFAULT_DECLAREDNAME_PREFIX);
        }
        return requirementUsage;
    }

    public PartUsage createComponent(Element parent) {
        PartUsage partUsage = null;
        Optional<Element> optionalTargetContainer = Optional.of(parent);
        if (!this.commonQueryService.isComponent(parent)) {
            optionalTargetContainer = this.commonQueryService.getStructurePackage(parent)
                    .map(Element.class::cast);
        }
        if (optionalTargetContainer.isPresent()) {
            Element targetContainer = optionalTargetContainer.get();
            partUsage = SysmlFactory.eINSTANCE.createPartUsage();
            this.metamodelMutationElementService.addChildInParent(targetContainer, partUsage);
            this.metamodelMutationElementService.initialize(partUsage);
            this.arcadiaLibraryServices.typeWithArcadiaComponent(partUsage);

            this.commonNamingService.setElementDefaultDeclaredName(partUsage, COMPONENT_DEFAULT_DECLAREDNAME_PREFIX);
        }
        return partUsage;
    }

    private PortUsage getOrCreateComponentPort(Feature feature, FeatureDirectionKind direction) {
        PortUsage result = null;
        if (this.commonQueryService.isComponent(feature)) {
            result = this.createComponentPort((PartUsage) feature, direction);
        } else if (this.commonQueryService.isComponentPort(feature)) {
            result = (PortUsage) feature;
        }
        return result;
    }

    public PortUsage createComponentPort(PartUsage container, FeatureDirectionKind direction) {
        container.unsetDirection();
        PortUsage portUsage = SysmlFactory.eINSTANCE.createPortUsage();
        portUsage.setDirection(direction);
        this.metamodelMutationElementService.addChildInParent(container, portUsage);
        this.metamodelMutationElementService.initialize(portUsage);
        this.arcadiaLibraryServices.typeWithArcadiaComponentPort(portUsage);

        this.commonNamingService.setElementDefaultDeclaredName(portUsage, COMPONENT_PORT_DEFAULT_DECLAREDNAME_PREFIX);
        return portUsage;
    }

    public PartUsage createActor(Element parent) {
        PartUsage partUsage = null;
        Optional<Element> optionalTargetContainer = Optional.of(parent);
        if (!this.commonQueryService.isComponent(parent)) {
            optionalTargetContainer = this.commonQueryService.getStructurePackage(parent)
                    .map(Element.class::cast);
        }
        if (optionalTargetContainer.isPresent()) {
            Element targetContainer = optionalTargetContainer.get();
            partUsage = SysmlFactory.eINSTANCE.createPartUsage();
            this.metamodelMutationElementService.addChildInParent(targetContainer, partUsage);
            this.commonUpdateService.setBooleanAttribute(partUsage, ARCADIA_PREFIX + ARCADIA_COMPONENT, ARCADIA_IS_ACTOR, true);
            this.metamodelMutationElementService.initialize(partUsage);
            this.arcadiaLibraryServices.typeWithArcadiaComponent(partUsage);

            this.commonNamingService.setElementDefaultDeclaredName(partUsage, ACTOR_DEFAULT_DECLAREDNAME_PREFIX);
        }
        return partUsage;

    }

    public ActionUsage createFunction(Element parent) {
        ActionUsage actionUsage = null;
        Optional<Element> optionalParent = Optional.ofNullable(parent)
                .filter(element -> this.commonQueryService.isFunction(element) || this.commonQueryService.isFunctionSubPackage(element))
                .or(() -> this.commonQueryService.getFunctionsPackage(parent)
                        .flatMap(this.commonQueryService::getRootFunction))
                .or(() -> this.commonQueryService.getFunctionsPackage(parent)
                        .filter(functionsPackage -> functionsPackage.equals(parent)));
        if (optionalParent.isPresent()) {
            actionUsage = SysmlFactory.eINSTANCE.createActionUsage();
            this.metamodelMutationElementService.addChildInParent(optionalParent.get(), actionUsage);
            this.arcadiaLibraryServices.typeWithArcadiaFunction(actionUsage);
            this.metamodelMutationElementService.initialize(actionUsage);

            this.commonNamingService.setElementDefaultDeclaredName(actionUsage, FUNCTION_DEFAULT_DECLAREDNAME_PREFIX);

            Optional<PartUsage> optionalAllocatingComponent = this.findAllocatingComponent(parent);
            if (optionalAllocatingComponent.isPresent()) {
                this.commonUpdateService.setPerformAction(optionalAllocatingComponent.get(), actionUsage);
            } else {
                this.logger.atWarn()
                        .setMessage("Cannot find allocating component for function {}")
                        .addArgument(actionUsage.getElementId())
                        .addKeyValue("actionUsageId", actionUsage.getElementId())
                        .addKeyValue("parentId", optionalParent.get().getElementId())
                        .log();
            }
        }
        return actionUsage;
    }

    public ItemUsage getOrCreateFunctionPort(Feature feature, FeatureDirectionKind direction) {
        ItemUsage result = null;
        if (this.commonQueryService.isFunction(feature)) {
            result = this.createFunctionPort((ActionUsage) feature, direction);
        } else if (this.commonQueryService.isFunctionPort(feature)) {
            result = (ItemUsage) feature;
        }
        return result;
    }

    public ItemUsage createFunctionPort(ActionUsage container, FeatureDirectionKind direction) {
        ItemUsage itemUsage = SysmlFactory.eINSTANCE.createItemUsage();
        itemUsage.setDirection(direction);
        this.metamodelMutationElementService.addChildInParent(container, itemUsage);
        this.metamodelMutationElementService.initialize(itemUsage);
        this.arcadiaLibraryServices.typeWithExchangeItem(itemUsage);
        String defaultName = this.commonNamingService.getFunctionPortDefaultDeclaredNamePrefix(direction);
        this.commonNamingService.setElementDefaultDeclaredName(itemUsage, defaultName);

        return itemUsage;
    }

    public FlowUsage createFunctionalExchange(Feature source, Feature target) {
        Optional<Package> optionalSourceFunctionsPackage = this.commonQueryService.getFunctionsPackage(source);
        Optional<Package> optionalTargetFunctionsPackage = this.commonQueryService.getFunctionsPackage(target);

        if (optionalSourceFunctionsPackage.isPresent() && optionalSourceFunctionsPackage.equals(optionalTargetFunctionsPackage)) {

            if (this.commonQueryService.canCreateFunctionalExchange(source, target)) {

                Feature sourcePort = this.getOrCreateFunctionPort(source, FeatureDirectionKind.OUT);
                Feature targetPort = this.getOrCreateFunctionPort(target, FeatureDirectionKind.IN);

                Optional<Namespace> optionalFunctionalExchangeParent = this.commonQueryService.findClosestCommonAncestor(source, target,
                        e -> this.commonQueryService.isFunction(e) || this.commonQueryService.isFunctionsPackage(e));
                if (optionalFunctionalExchangeParent.isPresent()) {

                    // We can't use diagramMutationElementService#createFlowUsage here because the way SysON computes FlowUsage container doesn't work with Capella for SysON.
                    FlowUsage functionalExchange = this.metamodelMutationElementService.createFlowUsage(sourcePort, targetPort, source, target, optionalFunctionalExchangeParent.get());

                    this.metamodelMutationElementService.initialize(functionalExchange);
                    this.arcadiaLibraryServices.typeWithArcadiaFunctionalExchange(functionalExchange);

                    this.commonNamingService.setElementDefaultDeclaredName(functionalExchange, FUNCTIONAL_EXCHANGE_DEFAULT_DECLAREDNAME_PREFIX);
                    return functionalExchange;
                }

            }
        }
        return null;
    }

    public InterfaceUsage createComponentExchange(Feature source, Feature target) {
        Optional<Package> optionalSourceStructurePackage = this.commonQueryService.getStructurePackage(source);
        Optional<Package> optionalTargetStructurePackage = this.commonQueryService.getStructurePackage(target);

        if (optionalSourceStructurePackage.isPresent() && optionalSourceStructurePackage.equals(optionalTargetStructurePackage)) {

            if (this.commonQueryService.canCreateComponentExchange(source, target)) {

                PortUsage sourcePort = this.getOrCreateComponentPort(source, FeatureDirectionKind.OUT);
                PortUsage targetPort = this.getOrCreateComponentPort(target, FeatureDirectionKind.IN);

                Optional<Namespace> optionalComponentExchangeParent = this.commonQueryService.findClosestCommonAncestor(source, target,
                        e -> this.commonQueryService.isComponent(e) || this.commonQueryService.isStructurePackage(e));
                if (optionalComponentExchangeParent.isPresent()) {
                    InterfaceUsage componentExchange = this.metamodelMutationElementService.createInterfaceUsage(sourcePort, targetPort, source, target, optionalComponentExchangeParent.get());
                    this.metamodelMutationElementService.initialize(componentExchange);
                    this.arcadiaLibraryServices.typeWithArcadiaComponentExchange(componentExchange);

                    this.commonNamingService.setElementDefaultDeclaredName(componentExchange, COMPONENT_EXCHANGE_DEFAULT_DECLAREDNAME_PREFIX);
                    return componentExchange;
                }
            }
        }
        return null;
    }

    /**
     * Creates an allocation owned by the component exchange, or returns the existing allocation for these endpoints.
     * Returns {@code null} if either endpoint is not an Arcadia exchange of the expected kind.
     */
    public AllocationUsage createExchangeAllocation(FlowUsage functionalExchange, InterfaceUsage componentExchange) {
        if (!this.commonQueryService.isFunctionalExchange(functionalExchange) || !this.commonQueryService.isComponentExchange(componentExchange)) {
            return null;
        }
        var queryService = new ModelQueryAQLService();
        return this.commonQueryService.getExchangeAllocations(componentExchange).stream()
                .filter(allocation -> functionalExchange.equals(queryService.getSourceAllocateEdge(allocation)))
                .findFirst()
                .orElseGet(() -> {
                    var allocation = this.metamodelMutationElementService.createAllocateEdge(functionalExchange, componentExchange);
                    componentExchange.getOwnedRelationship().add(allocation.getOwningRelationship());
                    this.metamodelMutationElementService.initialize(allocation);
                    this.arcadiaLibraryServices.typeWithLibrary(allocation, ARCADIA_PREFIX + ARCADIA_EXCHANGE_ALLOCATION, SysmlPackage.eINSTANCE.getAllocationDefinition());
                    return allocation;
                });
    }

    public AllocationUsage createDescribes(Element source, Element target) {
        if (this.commonQueryService.isRequirement(source)
                && (this.commonQueryService.isRequirement(target) || this.commonQueryService.isArcadiaElement(target))) {
            AllocationUsage allocation = this.metamodelMutationElementService.createAllocateEdge(source, target);
            this.metamodelMutationElementService.initialize(allocation);
            return allocation;
        }
        return null;
    }

    public OccurrenceUsage createCapability(Element parent) {
        return this.commonQueryService.getCapabilitiesPackage(parent)
                .map(capabilitiesPackage -> {
                    var capability = SysmlFactory.eINSTANCE.createOccurrenceUsage();
                    this.metamodelMutationElementService.addChildInParent(capabilitiesPackage, capability);
                    this.metamodelMutationElementService.initialize(capability);
                    this.arcadiaLibraryServices.typeWithArcadiaCapability(capability);
                    this.commonNamingService.setElementDefaultDeclaredName(capability, CAPABILITY_DEFAULT_DECLAREDNAME_PREFIX);
                    return capability;
                })
                .orElse(null);
    }

    public OccurrenceUsage createMission(Element parent) {
        return this.commonQueryService.getCapabilitiesPackage(parent)
                .map(capabilitiesPackage -> {
                    Package container = capabilitiesPackage;
                    if (parent instanceof Package pkg && EcoreUtil.isAncestor(capabilitiesPackage, pkg)) {
                        container = pkg;
                    }
                    var mission = SysmlFactory.eINSTANCE.createOccurrenceUsage();
                    this.metamodelMutationElementService.addChildInParent(container, mission);
                    this.metamodelMutationElementService.initialize(mission);
                    this.arcadiaLibraryServices.typeWithLibrary(mission, ARCADIA_PREFIX + ARCADIA_MISSION, SysmlPackage.eINSTANCE.getOccurrenceDefinition());
                    this.commonNamingService.setElementDefaultDeclaredName(mission, MISSION_DEFAULT_DECLAREDNAME_PREFIX);
                    return mission;
                })
                .orElse(null);
    }

    public Package createPackage(Element parent) {
        Package pkg = SysmlFactory.eINSTANCE.createPackage();
        this.metamodelMutationElementService.addChildInParent(parent, pkg);
        this.metamodelMutationElementService.initialize(pkg);
        this.commonNamingService.setElementDefaultDeclaredName(pkg, PACKAGE_DEFAULT_DECLAREDNAME_PREFIX);
        return pkg;
    }

    /**
     * Place the chain under the closest ancestor shared by all selected semantic elements that is a function
     * or a Functions package. If no such ancestor exists (including an empty selection), use the supplied container.
     * Creation requires the resulting parent to be a function, a Functions package, a function subpackage, or a capability.
     */
    public ActionUsage createFunctionalChain(Element container, List<Object> selectedObjects) {
        var selectedElements = selectedObjects.stream()
                .filter(Element.class::isInstance)
                .map(Element.class::cast)
                .toList();
        var commonAncestor = this.commonQueryService.findClosestCommonAncestor(selectedElements,
                candidate -> this.commonQueryService.isFunction(candidate) || this.commonQueryService.isFunctionsPackage(candidate));
        Element parent = container;
        if (commonAncestor.isPresent()) {
            parent = commonAncestor.get();
        }
        ActionUsage actionUsage = null;
        if (this.commonQueryService.isFunction(parent) || this.commonQueryService.isFunctionsPackage(parent)
                || this.commonQueryService.isFunctionSubPackage(parent) || this.commonQueryService.isCapability(parent)) {
            actionUsage = SysmlFactory.eINSTANCE.createActionUsage();
            this.metamodelMutationElementService.addChildInParent(parent, actionUsage);
            this.arcadiaLibraryServices.typeWithArcadiaFunctionalChain(actionUsage);
            this.metamodelMutationElementService.initialize(actionUsage);
            this.commonNamingService.setElementDefaultDeclaredName(actionUsage, ARCADIA_FUNCTIONAL_CHAIN);
            if (commonAncestor.isPresent()) {
                this.commonUpdateService.updateInvolvedFunctionalExchanges(actionUsage,
                        selectedObjects.stream()
                                .filter(FlowUsage.class::isInstance)
                                .map(FlowUsage.class::cast)
                                .toList());
            }
        }
        return actionUsage;
    }

    /**
     * Adds one exchange involvement and its endpoint function performances without duplicating existing involvements.
     * <p>
     * Invalid endpoints or a missing library reference leave the chain unchanged.
     *
     * @param functionalChain
     *            The owner of the involvement
     * @param exchange
     *            The element involved in the functional chain
     * @return The functional chain
     */
    public ActionUsage createFunctionalChainInvolvementLink(ActionUsage functionalChain, FlowUsage exchange) {
        if (this.commonQueryService.isFunctionalChain(functionalChain) && this.commonQueryService.isFunctionalExchange(exchange)) {
            if (!this.commonQueryService.getInvolvedFunctionalExchanges(functionalChain).contains(exchange)) {
                this.commonUpdateService.addFeatureReferenceValue(functionalChain, ARCADIA_PREFIX + ARCADIA_FUNCTIONAL_CHAIN,
                        ARCADIA_INVOLVED_FUNCTIONAL_EXCHANGES, exchange, SysmlPackage.eINSTANCE.getReferenceUsage());
            }
            var sourceFunction = this.commonQueryService.getFunctionalExchangeSourceFunction(exchange);
            if (!this.commonQueryService.getInvolvedFunctions(functionalChain).contains(sourceFunction)) {
                this.createFunctionalChainInvolvementFunction(functionalChain, sourceFunction);
            }
            var targetFunction = this.commonQueryService.getFunctionalExchangeTargetFunction(exchange);
            if (!this.commonQueryService.getInvolvedFunctions(functionalChain).contains(targetFunction)) {
                this.createFunctionalChainInvolvementFunction(functionalChain, targetFunction);
            }
        }
        return functionalChain;
    }

    /**
     * Creates a functional chain involvement function, without changing exchange involvements.
     *
     * @param functionalChain
     *            The owner of the involvement
     * @param function
     *            The element involved in the functional chain
     * @return The new perform link or {@code null} for invalid endpoints.
     */
    public PerformActionUsage createFunctionalChainInvolvementFunction(ActionUsage functionalChain, ActionUsage function) {
        PerformActionUsage performance = null;
        if (this.commonQueryService.isFunctionalChain(functionalChain) && this.commonQueryService.isFunction(function)) {
            performance = this.createActionPerformance(functionalChain, function, this.utilService.findByNameAndType(functionalChain,
                    ARCADIA_PREFIX + ARCADIA_FUNCTIONAL_CHAIN + PATH_SEPARATOR + ARCADIA_INVOLVED_FUNCTIONS, PerformActionUsage.class));
        }
        return performance;
    }

    /**
     * Creates a new performance of an existing functional chain.
     *
     * @param functionalChain
     *            The owner of the involvement
     * @param referencedFunctionalChain
     *            The element involved in the functional chain
     * @return The new perform link or {@code null} for invalid endpoints or indirect self-references.
     */
    public PerformActionUsage createFunctionalChainInvolvement(ActionUsage functionalChain, ActionUsage referencedFunctionalChain) {
        PerformActionUsage performance = null;
        if (this.commonQueryService.isFunctionalChain(functionalChain) && this.commonQueryService.isFunctionalChain(referencedFunctionalChain)
                && !this.wouldCreateFunctionalChainCycle(functionalChain, referencedFunctionalChain)) {
            this.createActionPerformance(functionalChain, referencedFunctionalChain, this.utilService.findByNameAndType(functionalChain,
                    ARCADIA_PREFIX + ARCADIA_FUNCTIONAL_CHAIN + PATH_SEPARATOR + ARCADIA_REFERENCED_FUNCTIONAL_CHAINS, PerformActionUsage.class));
        }
        return performance;
    }

    private boolean wouldCreateFunctionalChainCycle(ActionUsage functionalChain, ActionUsage referencedFunctionalChain) {
        var pending = new ArrayDeque<ActionUsage>();
        var visited = new HashSet<ActionUsage>();
        pending.add(referencedFunctionalChain);
        while (!pending.isEmpty()) {
            var chain = pending.removeFirst();
            if (chain == functionalChain) {
                return true;
            }
            if (visited.add(chain)) {
                pending.addAll(this.commonQueryService.getPerformedActions(chain, this.commonQueryService::isFunctionalChain));
            }
        }
        return false;
    }

    /**
     * Creates an asserted exchange context owned by an involvement flow.
     * <p>
     * The constraint takes ownership of the supplied expression.
     *
     * @param involvementLink
     *            The functional chain involvement link being contextualized
     * @param name
     *            The name of the context
     * @param expression
     *            The expression of the context
     * @return The new context constraint {@code null} if the flow is not owned by a functional chain or the expression
     *         is absent.
     */
    public AssertConstraintUsage createFunctionalChainExchangeContext(FlowUsage involvementLink, String name, Expression expression) {
        AssertConstraintUsage constraint = null;
        if (involvementLink != null && this.commonQueryService.isFunctionalChain(involvementLink.getOwner()) && expression != null) {
            constraint = SysmlFactory.eINSTANCE.createAssertConstraintUsage();
            this.metamodelMutationElementService.addChildInParent(involvementLink, constraint);
            this.metamodelMutationElementService.initialize(constraint);
            constraint.setDeclaredName(name);
            var resultMembership = SysmlFactory.eINSTANCE.createResultExpressionMembership();
            resultMembership.getOwnedRelatedElement().add(expression);
            constraint.getOwnedRelationship().add(resultMembership);
        }
        return constraint;
    }

    /**
     * Binds two involvements of the same function in the supplied functional chain.
     * <p>
     * Each chain reference must belong to the supplied owner and reference the corresponding involvement's chain. A
     * reference may be {@code null} only for an involvement directly owned by the supplied chain.
     *
     * @param owningFunctionalChain
     *            The chain that will own the binding.
     * @param sourceInvolvement
     *            The function involvement inside the source chain
     * @param targetInvolvement
     *            The function involvement inside the target chain
     * @param sourceChainReference
     *            The performance owned by owningFunctionalChain that references the source chain. Can be null
     * @param targetChainReference
     *            The performance owned by owningFunctionalChain that references the target chain. Can be null
     *
     * @return The new binding or {@code null} for invalid inputs.
     */
    public BindingConnectorAsUsage createFunctionalChainBinding(ActionUsage owningFunctionalChain, PerformActionUsage sourceInvolvement, PerformActionUsage targetInvolvement,
            PerformActionUsage sourceChainReference, PerformActionUsage targetChainReference) {
        BindingConnectorAsUsage binding = null;
        if (sourceInvolvement != null && targetInvolvement != null && this.commonQueryService.isFunctionalChain(owningFunctionalChain)) {
            var optFunction = this.commonQueryService.getPerformedAction(sourceInvolvement)
                    .filter(this.commonQueryService::isFunction);

            if (optFunction.isPresent() && optFunction.equals(this.commonQueryService.getPerformedAction(targetInvolvement))
                    && this.isFunctionalChainBindingReference(owningFunctionalChain, sourceInvolvement.getOwner(), sourceChainReference)
                    && this.isFunctionalChainBindingReference(owningFunctionalChain, targetInvolvement.getOwner(), targetChainReference)) {
                binding = this.metamodelMutationElementService.createBindingConnectorAsUsage(sourceInvolvement, targetInvolvement, sourceChainReference, targetChainReference,
                        owningFunctionalChain);
            }
        }
        return binding;
    }

    private boolean isFunctionalChainBindingReference(ActionUsage owningFunctionalChain, Element involvedChain, PerformActionUsage chainReference) {
        if (chainReference == null) {
            return involvedChain == owningFunctionalChain;
        }
        return chainReference.getOwner() == owningFunctionalChain && this.commonQueryService.getPerformedAction(chainReference).orElse(null) == involvedChain;
    }

    private PerformActionUsage createActionPerformance(ActionUsage functionalChain, ActionUsage action, Feature subsetFeature) {
        var performance = SysmlFactory.eINSTANCE.createPerformActionUsage();
        this.metamodelMutationElementService.addChildInParent(functionalChain, performance);
        var reference = SysmlFactory.eINSTANCE.createReferenceSubsetting();
        reference.setReferencedFeature(action);
        performance.getOwnedRelationship().add(reference);

        this.utilService.setSubsetting(performance, subsetFeature);
        return performance;
    }

    private Optional<PartUsage> findAllocatingComponent(Element parent) {
        Optional<PartUsage> allocatingComponent = Optional.empty();
        if (this.commonQueryService.isComponent(parent)) {
            allocatingComponent = Optional.of((PartUsage) parent);
        } else if (this.commonQueryService.isFunction(parent)) {
            allocatingComponent = this.commonQueryService.getAllocatingComponent((ActionUsage) parent);
        } else if (parent instanceof Package) {
            allocatingComponent = EMFUtils.getAncestors(ActionUsage.class, parent, this.commonQueryService::isFunction).stream()
                    .findFirst()
                    .flatMap(this.commonQueryService::getAllocatingComponent);
        }
        return allocatingComponent;
    }
}
