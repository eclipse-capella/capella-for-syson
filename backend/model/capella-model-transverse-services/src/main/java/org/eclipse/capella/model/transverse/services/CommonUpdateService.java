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

import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_DESCRIPTION;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_INVOLVED_COMPONENTS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_INVOLVED_FUNCTIONAL_EXCHANGES;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_PREFIX;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_REALIZATION;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.MODELING_METADATA_STATUS_INFO;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.PATH_SEPARATOR;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.STATUS;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EEnumLiteral;
import org.eclipse.syson.model.services.aql.ModelQueryAQLService;
import org.eclipse.syson.services.UtilService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.Documentation;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.EndFeatureMembership;
import org.eclipse.syson.sysml.Expression;
import org.eclipse.syson.sysml.Feature;
import org.eclipse.syson.sysml.FeatureDirectionKind;
import org.eclipse.syson.sysml.FeatureReferenceExpression;
import org.eclipse.syson.sysml.FeatureValue;
import org.eclipse.syson.sysml.FlowUsage;
import org.eclipse.syson.sysml.InterfaceUsage;
import org.eclipse.syson.sysml.ItemUsage;
import org.eclipse.syson.sysml.LiteralBoolean;
import org.eclipse.syson.sysml.LiteralExpression;
import org.eclipse.syson.sysml.Membership;
import org.eclipse.syson.sysml.MetadataUsage;
import org.eclipse.syson.sysml.ParameterMembership;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.PerformActionUsage;
import org.eclipse.syson.sysml.Redefinition;
import org.eclipse.syson.sysml.ReferenceUsage;
import org.eclipse.syson.sysml.Subsetting;
import org.eclipse.syson.sysml.Succession;
import org.eclipse.syson.sysml.SuccessionAsUsage;
import org.eclipse.syson.sysml.SysmlFactory;
import org.eclipse.syson.sysml.SysmlPackage;
import org.eclipse.syson.sysml.TransitionFeatureKind;
import org.eclipse.syson.sysml.TransitionUsage;
import org.eclipse.syson.sysml.Type;
import org.eclipse.syson.sysml.Usage;
import org.eclipse.syson.sysml.metamodel.services.MetamodelMutationElementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common semantic element update service.
 *
 * @author gdaniel
 */
public class CommonUpdateService {

    // We depend on this service only for some SysML business usage. It should be located in another SysON common
    // service since it does not depend on the view.
    // @technical-debt
    private final UtilService utilService;

    private final CommonQueryService commonQueryService;

    private final ArcadiaLibraryServices arcadiaLibraryServices;

    private final MetamodelMutationElementService metamodelMutationElementService;

    private final CommonDeletionService commonDeletionService;

    private final Logger logger = LoggerFactory.getLogger(CommonUpdateService.class);

    public CommonUpdateService() {
        this.utilService = new UtilService();
        this.commonQueryService = new CommonQueryService();
        this.arcadiaLibraryServices = new ArcadiaLibraryServices();
        this.metamodelMutationElementService = new MetamodelMutationElementService();
        this.commonDeletionService = new CommonDeletionService();
    }

    public Element setElementDescription(Element element, String newDescription) {
        var descriptionDoc = element.getDocumentation().stream()
                .filter(documentation -> ARCADIA_DESCRIPTION.equals(documentation.getDeclaredName()))
                .findFirst()
                .orElseGet(() -> {
                    Documentation documentation = SysmlFactory.eINSTANCE.createDocumentation();
                    documentation.setDeclaredName(ARCADIA_DESCRIPTION);
                    this.metamodelMutationElementService.addChildInParent(element, documentation);
                    return documentation;
                });
        descriptionDoc.setBody(newDescription);
        return element;
    }

    public Feature setCapabilityGeneralisationSource(Subsetting generalization, Usage oldCapability, Usage newCapability) {
        Usage capability;
        if (!this.commonQueryService.isCapability(newCapability)) {
            capability = oldCapability;
        } else if (this.commonQueryService.getGeneralizationReferenceValue(newCapability).contains(generalization.getSubsettedFeature())) {
            this.logger.atWarn()
                    .setMessage("Cannot reconnect capability generalization source because it would create a duplicate link")
                    .addKeyValue("generalizationId", generalization.getElementId())
                    .addKeyValue("oldCapabilityId", oldCapability.getElementId())
                    .addKeyValue("newCapabilityId", newCapability.getElementId())
                    .log();
            capability = oldCapability;
        } else {
            capability = newCapability;
            generalization.setSubsettingFeature(newCapability);
            generalization.setSpecific(newCapability);
            newCapability.getOwnedRelationship().add(generalization);
        }

        return capability;
    }

    public Feature setCapabilityGeneralisationTarget(Subsetting generalization, Usage oldCapability, Usage newCapability) {
        Usage capability;
        if (!this.commonQueryService.isCapability(newCapability)) {
            capability = oldCapability;
        } else if (this.commonQueryService.getGeneralizationReferenceValue(generalization.getSubsettingFeature()).contains(newCapability)) {
            this.logger.atWarn()
                    .setMessage("Cannot reconnect capability generalization target because it would create a duplicate link")
                    .addKeyValue("generalizationId", generalization.getElementId())
                    .addKeyValue("oldCapabilityId", oldCapability.getElementId())
                    .addKeyValue("newCapabilityId", newCapability.getElementId())
                    .log();
            capability = oldCapability;
        } else {
            capability = newCapability;
            generalization.setSubsettedFeature(newCapability);
            generalization.setGeneral(newCapability);
        }
        return capability;
    }

    public Usage setCapabilityInvolvementTarget(Usage capability, PartUsage oldComponent, PartUsage newComponent) {
        if (!this.commonQueryService.canCreateCapabilityInvolvement(capability, newComponent)) {
            this.logger.atWarn()
                    .setMessage("Cannot reconnect capability involvement target because the endpoints are invalid or the link already exists")
                    .addKeyValue("capabilityId", capability.getElementId())
                    .addKeyValue("oldComponentId", oldComponent.getElementId())
                    .log();
            return capability;
        }
        this.deleteFeaturesFromReference(capability, this.commonQueryService.getArcadiaType(capability).orElseThrow(),
                ARCADIA_INVOLVED_COMPONENTS, SysmlPackage.eINSTANCE.getPartUsage(), List.of(oldComponent));
        this.addFeatureReferenceValue(capability, this.commonQueryService.getArcadiaType(capability).orElseThrow(),
                ARCADIA_INVOLVED_COMPONENTS, newComponent, SysmlPackage.eINSTANCE.getPartUsage());
        return capability;
    }

    public Usage setCapabilityInvolvementSource(Usage oldCapability, Usage newCapability, PartUsage component) {
        if (!this.commonQueryService.canCreateCapabilityInvolvement(newCapability, component)) {
            this.logger.atWarn()
                    .setMessage("Cannot reconnect capability involvement source because the endpoints are invalid or the link already exists")
                    .addKeyValue("oldCapabilityId", oldCapability.getElementId())
                    .addKeyValue("componentId", component.getElementId())
                    .log();
            return oldCapability;
        }
        this.deleteFeaturesFromReference(oldCapability, this.commonQueryService.getArcadiaType(oldCapability).orElseThrow(),
                ARCADIA_INVOLVED_COMPONENTS, SysmlPackage.eINSTANCE.getPartUsage(), List.of(component));
        if (this.commonQueryService.getInvolvedComponents(oldCapability).isEmpty()) {
            this.deleteReference(oldCapability, ARCADIA_INVOLVED_COMPONENTS);
        }
        this.addFeatureReferenceValue(newCapability, this.commonQueryService.getArcadiaType(newCapability).orElseThrow(),
                ARCADIA_INVOLVED_COMPONENTS, component, SysmlPackage.eINSTANCE.getPartUsage());
        return newCapability;
    }

    public Usage setBooleanAttribute(Usage usage, String prefix, String attributeName, boolean newValue) {
        Optional<LiteralBoolean> optionalExitingValue = this.commonQueryService.getFeatureReferenceExpression(usage, attributeName)
                .filter(LiteralBoolean.class::isInstance)
                .map(LiteralBoolean.class::cast);

        // If the value is already set, we retrieve it to set the new value.
        var descriptionValue = optionalExitingValue.orElseGet(() -> this.createLiteralBooleanAttribute(usage, prefix, attributeName));
        descriptionValue.setValue(newValue);
        return usage;
    }

    /**
     * Set a reference defined in the Arcadia library.
     *
     * @param usage
     *         the current Usage owining the reference.
     * @param prefix
     *         the reference name prefix (the containing namespace).
     * @param referenceName
     *         the reference name.
     * @param newValue
     *         the reference new value (a list of object or a single value).
     * @param referenceUsageType
     *         the type of the referenced usage: (ItemUsage, FlowUsage etc.)
     * @return the current usage for convenience.
     */
    public Usage setArcadiaReferenceFeature(Usage usage, String prefix, String referenceName, Object newValue, String referenceUsageType) {
        var optionalType = Optional.ofNullable(SysmlPackage.eINSTANCE.getEClassifier(referenceUsageType)).filter(EClass.class::isInstance).map(EClass.class::cast);
        if (optionalType.isPresent()) {
            var type = optionalType.get();
            if (newValue instanceof List<?> newValues) {
                // Sirius Web provides a list with one element if zero or one element is already set. If two elements are
                // set, Sirius web provide the new feature values list.
                List<Feature> features = newValues.stream().filter(Feature.class::isInstance).map(Feature.class::cast).toList();
                if (features.size() > 1) {
                    this.setFeatureReferenceValues(usage, prefix, referenceName, features, type);
                } else {
                    features.forEach(feature -> this.addFeatureReferenceValue(usage, prefix, referenceName, feature, type));
                }

            } else if (newValue instanceof Feature feature) {
                this.addFeatureReferenceValue(usage, prefix, referenceName, feature, type);
            }
        }
        return usage;
    }

    public void deleteFeaturesFromReference(Usage usage, String prefix, String attributeName, EClass referencedFeatureType, List<Feature> features) {
        var newValues = new ArrayList<>(this.commonQueryService.getFeatureReferenceValue(usage, attributeName));
        features.forEach(newValues::remove);
        this.setFeatureReferenceValues(usage, prefix, attributeName, newValues, referencedFeatureType);
    }

    private Optional<Usage> retrieveUsageFromReferenceName(Usage usage, String referenceName) {
        return usage.getNestedUsage().stream()
                .filter(nestedUsage -> referenceName.equals(nestedUsage.getName()))
                .findFirst();
    }

    public void deleteReference(Usage usage, String referenceName) {
        this.retrieveUsageFromReferenceName(usage, referenceName)
                .ifPresent(this.commonDeletionService::deleteReferenceUsage);
    }

    public void setFeatureReferenceValues(Usage usage, String libraryPrefix, String attributeName, List<Feature> newValues, EClass referencedFeatureType) {
        this.deleteReference(usage, attributeName);
        this.createFeatureReference(usage, libraryPrefix, attributeName, newValues, referencedFeatureType);
    }

    public void addFeatureReferenceValue(Usage usage, String libraryPrefix, String attributeName, Feature newValue, EClass referencedFeatureType) {
        List<Feature> newValues = new ArrayList<>(this.commonQueryService.getFeatureReferenceValue(usage, attributeName));
        newValues.add(newValue);
        this.deleteReference(usage, attributeName);
        this.createFeatureReference(usage, libraryPrefix, attributeName, newValues, referencedFeatureType);
    }

    /**
     * Replaces the involved exchanges and adds their endpoint function involvements, preserving existing function
     * involvements.
     * <p>
     * Empty values clear only the exchange involvements. Invalid endpoints or an unavailable Arcadia reference leave
     * the model unchanged.
     *
     * @param functionalChain
     *            the owner of the involvement links
     * @param values
     *            the involved functional exchanges
     */
    public void updateInvolvedFunctionalExchanges(ActionUsage functionalChain, List<FlowUsage> values) {
        if (this.commonQueryService.isFunctionalChain(functionalChain) && values.stream().allMatch(this.commonQueryService::isFunctionalExchange)) {
            var exchanges = values.stream().distinct().toList();
            if (!this.commonQueryService.getInvolvedFunctionalExchanges(functionalChain).equals(exchanges)) {
                this.deleteReference(functionalChain, ARCADIA_INVOLVED_FUNCTIONAL_EXCHANGES);
            }
            var creationService = new CommonCreationService();
            exchanges.forEach(exchange -> creationService.createFunctionalChainInvolvementLink(functionalChain, exchange));
        }
    }

    /**
     * Creates and returns a succession owned by the functional chain, from the source performance to the target
     * performance.
     * <p>
     * Existing involvements and successions are preserved.
     *
     * @param functionalChain
     *            The owner of the succession
     * @param source
     *            The source element
     * @param target
     *            The target element
     * @return The new succession
     *
     */
    public SuccessionAsUsage createFunctionalChainSuccession(ActionUsage functionalChain, PerformActionUsage source, PerformActionUsage target) {
        var succession = SysmlFactory.eINSTANCE.createSuccessionAsUsage();
        this.metamodelMutationElementService.addChildInParent(functionalChain, succession);
        this.metamodelMutationElementService.initialize(succession);
        this.createSuccessionEnds(succession, source, target);
        return succession;
    }

    /**
     * Creates a guarded succession between the supplied actions, owned by the functional chain.
     * <p>
     * The returned transition owns the supplied guard expression. Existing sequencing is preserved.
     *
     * @param functionalChain
     *            The owner of the succession
     * @param source
     *            The source of the succession
     * @param target
     *            The target of the succession
     * @param guardExpression
     *            The guardExpression
     * @return The new succession
     */
    public TransitionUsage createFunctionalChainGuardedSuccession(ActionUsage functionalChain, ActionUsage source, ActionUsage target, Expression guardExpression) {
        var transition = SysmlFactory.eINSTANCE.createTransitionUsage();
        this.metamodelMutationElementService.addChildInParent(functionalChain, transition);
        var sourceMembership = SysmlFactory.eINSTANCE.createMembership();
        sourceMembership.setMemberElement(source);
        transition.getOwnedRelationship().add(sourceMembership);

        var succession = SysmlFactory.eINSTANCE.createSuccession();
        this.metamodelMutationElementService.addChildInParent(transition, succession);
        this.metamodelMutationElementService.initialize(succession);
        this.createSuccessionEnds(succession, source, target);

        var guardMembership = SysmlFactory.eINSTANCE.createTransitionFeatureMembership();
        guardMembership.setKind(TransitionFeatureKind.GUARD);
        guardMembership.getOwnedRelatedElement().add(guardExpression);
        transition.getOwnedRelationship().add(guardMembership);
        this.metamodelMutationElementService.initialize(transition);
        return transition;
    }

    private void createSuccessionEnds(Succession succession, ActionUsage source, ActionUsage target) {
        Stream.of(source, target).forEachOrdered(endpoint -> {
            var membership = SysmlFactory.eINSTANCE.createEndFeatureMembership();
            var end = SysmlFactory.eINSTANCE.createReferenceUsage();
            end.setIsEnd(true);
            var reference = SysmlFactory.eINSTANCE.createReferenceSubsetting();
            reference.setReferencedFeature(endpoint);
            end.getOwnedRelationship().add(reference);
            membership.getOwnedRelatedElement().add(end);
            succession.getOwnedRelationship().add(membership);
        });
    }

    private LiteralBoolean createLiteralBooleanAttribute(Usage usage, String prefix, String attributeName) {
        LiteralBoolean literalBoolean = SysmlFactory.eINSTANCE.createLiteralBoolean();
        this.redefineFeature(usage, prefix, attributeName, List.of(literalBoolean), SysmlPackage.eINSTANCE.getAttributeUsage());
        return literalBoolean;
    }

    private void redefineFeature(Usage usage, String prefix, String attributeName, List<Expression> values, EClass referencedFeatureType) {
        String libraryFeatureAbsolutePath = prefix + PATH_SEPARATOR + attributeName;

        // Step 1 : We try to retrieve the Reference Usage if it is already defined.
        Optional<ReferenceUsage> optionalReferenceUsage = usage.getNestedReference().stream()
                .filter(referenceUsage -> attributeName.equals(referenceUsage.getName()))
                .findFirst()
                .or(() -> this.createReferenceUsage(usage, referencedFeatureType, libraryFeatureAbsolutePath));

        optionalReferenceUsage.ifPresent(referenceUsage -> this.addFeatureValue(referenceUsage, values));
    }

    private void addFeatureValue(Feature feature, List<Expression> values) {
        if (!values.isEmpty()) {
            var featureValue = SysmlFactory.eINSTANCE.createFeatureValue();
            feature.getOwnedRelationship().add(featureValue);
            if (values.size() == 1) {
                featureValue.getOwnedRelatedElement().add(values.getFirst());
            } else {
                var operatorExpression = SysmlFactory.eINSTANCE.createOperatorExpression();
                operatorExpression.setOperator(",");
                values.forEach(value -> operatorExpression.getOwnedRelationship().add(this.createParameter(value)));
                featureValue.getOwnedRelatedElement().add(operatorExpression);
            }
        }
    }

    private ParameterMembership createParameter(Expression value) {
        ParameterMembership parameterMembership = SysmlFactory.eINSTANCE.createParameterMembership();
        Feature feature = SysmlFactory.eINSTANCE.createFeature();
        feature.setDirection(FeatureDirectionKind.IN);
        parameterMembership.getOwnedRelatedElement().add(feature);
        this.addFeatureValue(feature, List.of(value));
        return parameterMembership;
    }

    private Optional<ReferenceUsage> createReferenceUsage(Usage usage, EClass referencedFeatureType, String libraryFeatureAbsolutePath) {

        // Step 1 : We retrieve the Usage defined in the library.
        Optional<Usage> optionalUsage = Optional.ofNullable(this.utilService.findByNameAndType(usage, libraryFeatureAbsolutePath, Usage.class))
                .filter(referencedFeatureType::isInstance);
        if (optionalUsage.isPresent()) {

            // Step 2 : we create the Reference Usage
            ReferenceUsage referenceUsage = SysmlFactory.eINSTANCE.createReferenceUsage();
            this.metamodelMutationElementService.addChildInParent(usage, referenceUsage);

            // Step 3 : We set the redefinition referencing the library usage (ref usage or attribute usage).
            Redefinition redefinition = SysmlFactory.eINSTANCE.createRedefinition();
            redefinition.setRedefinedFeature(optionalUsage.get());
            redefinition.setRedefiningFeature(referenceUsage);
            referenceUsage.getOwnedRelationship().add(redefinition);
            return Optional.of(referenceUsage);
        }
        return Optional.empty();
    }

    /**
     * Redefine a multi-valued reference attribute from a library in a given usage.
     *
     * @param usage
     *         The usage where the redefinition will be applied
     * @param targets
     *         The list of target elements you want to reference
     */
    private void createFeatureReference(Usage usage, String libraryPrefix, String attributeName, List<?> targets, EClass referencedFeatureType) {
        List<Expression> values = this.createFeatureReferenceExpression(targets);
        this.redefineFeature(usage, libraryPrefix, attributeName, values, referencedFeatureType);
    }

    private List<Expression> createFeatureReferenceExpression(List<?> targets) {
        List<Expression> values = new ArrayList<>();
        for (Object target : targets) {
            if (target instanceof Feature targetFeature) {
                FeatureReferenceExpression featureReferenceExpression = SysmlFactory.eINSTANCE.createFeatureReferenceExpression();
                var membership = SysmlFactory.eINSTANCE.createMembership();
                featureReferenceExpression.getOwnedRelationship().add(membership);
                membership.setMemberElement(targetFeature);
                values.add(featureReferenceExpression);
            }
        }
        return values;
    }

    public Feature setFeatureDirection(Feature feature, Object newValue) {
        String literalValue = newValue.toString();
        if (newValue instanceof EEnumLiteral newValEnumLiteral) {
            literalValue = newValEnumLiteral.getLiteral();
        }
        FeatureDirectionKind direction = FeatureDirectionKind.get(literalValue);
        if (direction != null) {
            FeatureDirectionKind oppositeDirection = this.getOppositeDirection(direction);
            if (oppositeDirection != null) {
                this.getConnectedPortsToInvert(feature).ifPresent(connectedPortsToInvert -> {
                    var portsWithUpdatedDirection = new ArrayList<>(connectedPortsToInvert);
                    portsWithUpdatedDirection.add(feature);
                    feature.setDirection(direction);
                    connectedPortsToInvert.forEach(connectedPort -> connectedPort.setDirection(this.getOppositeDirection(connectedPort.getDirection())));
                    this.updateFunctionalExchangeEnds(portsWithUpdatedDirection);
                });
            } else {
                feature.setDirection(direction);
            }
        } else {
            feature.unsetDirection();
        }
        return feature;
    }

    private void updateFunctionalExchangeEnds(List<Feature> portsWithUpdatedDirection) {
        this.commonQueryService.getFunctionalExchanges(portsWithUpdatedDirection.getFirst())
                .forEach(functionalExchange -> {
                    Feature source = (Feature) this.commonQueryService.getFunctionalExchangeSource(functionalExchange);
                    Feature target = (Feature) this.commonQueryService.getFunctionalExchangeTarget(functionalExchange);
                    var endFeatureMemberships = functionalExchange.getOwnedFeatureMembership().stream()
                            .filter(EndFeatureMembership.class::isInstance)
                            .toList();
                    functionalExchange.getOwnedRelationship().removeAll(endFeatureMemberships);
                    this.metamodelMutationElementService.setConnectorEnds(functionalExchange, target, source, target.getOwner(), source.getOwner(), functionalExchange.getOwner());
                });
    }

    private Optional<List<Feature>> getConnectedPortsToInvert(Feature feature) {
        var connectedPortsToInvert = new ArrayList<Feature>();
        connectedPortsToInvert.add(feature);
        if (!this.collectConnectedPortsToInvert(feature, null, connectedPortsToInvert)) {
            this.logger.atWarn()
                    .setMessage("Cannot update port direction because connected ports contain a cycle")
                    .addKeyValue("featureId", feature.getElementId())
                    .log();
            return Optional.empty();
        }
        connectedPortsToInvert.removeFirst();
        return Optional.of(connectedPortsToInvert);
    }

    /**
     * Collects the ports that must be inverted to preserve the direction consistency of the connected ports.
     *
     * Only ports connected through an opposite {@code IN}/{@code OUT} direction relationship are collected. The collection stops when such a relationship forms a cycle.
     *
     * @param currentPort
     *         the port currently traversed
     * @param previousPort
     *         the port from which the current port was reached, or {@code null} for the initial port
     * @param connectedPortsToInvert
     *         the ports collected during the traversal
     * @return {@code true} if no cycle is found, {@code false} otherwise
     */
    private boolean collectConnectedPortsToInvert(Feature currentPort, Feature previousPort, List<Feature> connectedPortsToInvert) {
        var cycleDetected = false;
        for (Feature connectedPort : this.commonQueryService.getOppositeConnectedFeatures(currentPort)) {
            if (!cycleDetected && !Objects.equals(connectedPort, previousPort)
                    && this.getOppositeDirection(currentPort.getDirection()) == connectedPort.getDirection()) {
                if (connectedPortsToInvert.contains(connectedPort)) {
                    cycleDetected = true;
                } else {
                    connectedPortsToInvert.add(connectedPort);
                    cycleDetected = !this.collectConnectedPortsToInvert(connectedPort, currentPort, connectedPortsToInvert);
                }
            }
        }
        return !cycleDetected;
    }

    private FeatureDirectionKind getOppositeDirection(FeatureDirectionKind direction) {
        return switch (direction) {
            case IN -> FeatureDirectionKind.OUT;
            case OUT -> FeatureDirectionKind.IN;
            default -> null;
        };
    }

    public Element setPerformAction(Element ownerElement, ActionUsage function) {
        PerformActionUsage performActionUsage = this.createPerformAction(ownerElement);

        var referenceSubsetting = SysmlFactory.eINSTANCE.createReferenceSubsetting();
        referenceSubsetting.setReferencedFeature(function);
        performActionUsage.getOwnedRelationship().add(referenceSubsetting);

        return ownerElement;
    }

    /**
     * Creates a perform action in the provided {@code ownerElement}.
     *
     * @param ownerElement
     *         the element containing the perform action
     * @return the perform action
     * @technical-debt this method is copied from org.eclipse.syson.diagram.services.DiagramMutationElementService, since the SysON implementation cannot be reused in this class (it requires a
     *         Spring context we don't want to have in this service)
     */
    private PerformActionUsage createPerformAction(Element ownerElement) {
        Membership featureMember = this.metamodelMutationElementService.createMembership(ownerElement);
        ownerElement.getOwnedRelationship().add(featureMember);
        PerformActionUsage performAction = SysmlFactory.eINSTANCE.createPerformActionUsage();
        featureMember.getOwnedRelatedElement().add(performAction);
        return performAction;
    }

    /**
     * Sets the status kind of the provided {@code feature} to {@code newValue}.
     * <p>
     * This method expects the provided {@code feature} to be part of a {@link org.eclipse.emf.ecore.resource.ResourceSet} containing the Arcadia library. If it is not the case then the status kind
     * won't be set.
     *
     * @param feature
     *         the feature to set
     * @param newValue
     *         the status kind value to set
     * @return the updated feature
     */
    public Feature setStatusKind(Feature feature, String newValue) {
        this.unSetUsageStatusKind(feature);
        if (newValue != null) {
            this.commonQueryService.getStatusKindEnum(feature).stream()
                    .filter(Objects::nonNull)
                    .filter(statusKind -> newValue.equals(statusKind.getDeclaredName()))
                    .findFirst()
                    .ifPresent(newStatusEnumElt -> {
                        var metaDataUsage = SysmlFactory.eINSTANCE.createMetadataUsage();
                        this.metamodelMutationElementService.addChildInParent(feature, metaDataUsage);
                        this.arcadiaLibraryServices.typeWithLibrary(metaDataUsage, MODELING_METADATA_STATUS_INFO, SysmlPackage.eINSTANCE.getMetadataDefinition());
                        this.setFeatureReferenceValues(metaDataUsage, MODELING_METADATA_STATUS_INFO, STATUS, List.of(newStatusEnumElt),
                                SysmlPackage.eINSTANCE.getAttributeUsage());
                    });
        }
        return feature;
    }

    public void unSetUsageStatusKind(Feature feature) {
        feature.getOwnedElement().stream()
                .filter(MetadataUsage.class::isInstance)
                .map(MetadataUsage.class::cast)
                .filter(this.commonQueryService::isStatusInfo)
                .findFirst()
                .ifPresent(this.commonDeletionService::delete);
    }

    public void updatePayload(FlowUsage flowUsage, String payloadQualifiedName, List<? extends Feature> values) {
        var redefinedPayload = this.utilService.findByNameAndType(flowUsage, payloadQualifiedName, Feature.class);
        Optional.ofNullable(flowUsage.getPayloadFeature()).ifPresent(this.commonDeletionService::delete);
        if (!values.isEmpty()) {
            var payloadFeature = SysmlFactory.eINSTANCE.createPayloadFeature();
            this.metamodelMutationElementService.addChildInParent(flowUsage, payloadFeature);
            Redefinition redefinition = SysmlFactory.eINSTANCE.createRedefinition();
            redefinition.setRedefinedFeature(redefinedPayload);
            redefinition.setRedefiningFeature(payloadFeature);
            payloadFeature.getOwnedRelationship().add(redefinition);
            this.addFeatureValue(payloadFeature, this.createFeatureReferenceExpression(values));
        }
    }

    /**
     * Replaces the allocated exchanges, preserving allocations that are still selected and leaving the model unchanged for invalid endpoints.
     */
    public void updateAllocatedFunctionalExchanges(InterfaceUsage componentExchange, List<FlowUsage> values) {
        if (this.commonQueryService.isComponentExchange(componentExchange) && values.stream().allMatch(this.commonQueryService::isFunctionalExchange)) {
            var queryService = new ModelQueryAQLService();
            // Instantiate locally because CommonCreationService constructs a CommonUpdateService.
            var creationService = new CommonCreationService();
            this.commonQueryService.getExchangeAllocations(componentExchange).stream()
                    .filter(allocation -> !values.contains(queryService.getSourceAllocateEdge(allocation)))
                    .forEach(this.commonDeletionService::deleteReferenceUsage);
            values.stream()
                .distinct()
                .forEach(value -> creationService.createExchangeAllocation(value, componentExchange));
        }
    }

    public Usage setRealized(Usage usage, Object newValue) {
        List<Feature> newValues = this.computeUpdatedValues(newValue, this.commonQueryService.getRealized(usage));
        if (newValues.stream().allMatch(this.commonQueryService.getRealizableElements(usage)::contains)) {
            this.updateRealized(usage, newValues);
        }
        return usage;
    }

    public void removeRealized(Usage usage, Feature realizedElement) {
        List<Feature> values = new ArrayList<>(this.commonQueryService.getRealized(usage));
        values.remove(realizedElement);
        this.updateRealized(usage, values);
    }

    public void clearRealized(Usage usage) {
        this.updateRealized(usage, List.of());
    }

    private void updateRealized(Usage usage, List<Feature> newValues) {
        if (!this.commonQueryService.getRealized(usage).equals(newValues)) {
            this.commonQueryService.getRealizations(usage).forEach(this.commonDeletionService::deleteReferenceUsage);
            for (Feature realized : newValues) {
                var allocation = this.metamodelMutationElementService.createAllocateEdge(realized, usage);
                // Arcadia requires the realizing element to own the allocation.
                usage.getOwnedRelationship().add(allocation.getOwningRelationship());
                this.metamodelMutationElementService.initialize(allocation);
                this.arcadiaLibraryServices.typeWithLibrary(allocation, ARCADIA_PREFIX + ARCADIA_REALIZATION, SysmlPackage.eINSTANCE.getAllocationDefinition());
            }
        }
    }

    /**
     * Computes the updated values from the given input.
     * <p>
     * If the input contains at most one feature, it is appended to the existing values. Otherwise, the supplied features replace the existing ones. Duplicates are removed after merging, preserving
     * encounter order.
     *
     * @param newValue
     *         a feature or a list of features; null or unsupported input retains the existing values
     * @param existingValues
     *         a list of features
     * @return the distinct updated values
     */
    private List<Feature> computeUpdatedValues(Object newValue, List<? extends Feature> existingValues) {
        List<Feature> values = new ArrayList<>();
        if (newValue instanceof List<?> newValues) {
            values.addAll(newValues.stream()
                    .filter(Feature.class::isInstance)
                    .map(Feature.class::cast)
                    .toList());
        } else if (newValue instanceof Feature feature) {
            values.add(feature);
        }
        if (values.size() <= 1) {
            values.addAll(existingValues);
        }
        return values.stream().distinct().toList();
    }

    /**
     * Binds exchange items from the same perspective's Interfaces package to an input or output function port.
     *
     * If newValue is an empty list -> no action <br> If newValue is a single interface -> add it to the existing elements <br> If newValue is a collection of elements -> replace the existing
     * collection by the new one
     *
     * @param functionPort
     *         the function port
     * @param newValue
     *         an exchange item or a list of exchange items
     * @return the function port for convenience
     */
    public Usage setFunctionPortExchangeItems(Usage functionPort, Object newValue) {
        List<Feature> exchangeItems = this.computeUpdatedValues(newValue, this.commonQueryService.getFunctionPortExchangeItems(functionPort));
        if (this.commonQueryService.areInterfacesExchangeItems(functionPort, exchangeItems)) {
            this.updateFunctionPortExchangeItems(functionPort, exchangeItems);
        }
        return functionPort;
    }

    private void updateFunctionPortExchangeItems(Usage functionPort, List<Feature> newExchangeItems) {
        List<ItemUsage> existingExchangeItems = this.commonQueryService.getFunctionPortExchangeItems(functionPort);
        if (!existingExchangeItems.equals(newExchangeItems) && this.commonQueryService.isFunctionPort(functionPort)) {
            this.setFunctionPortExchangeItemsReferences(functionPort, newExchangeItems);
        }
    }

    private void setFunctionPortExchangeItemsReferences(Usage functionPort, List<Feature> newExchangeItems) {
        this.deleteFunctionPortExchangeItemsReference(functionPort);
        if (!newExchangeItems.isEmpty()) {
            this.addFeatureValue(functionPort, this.createFeatureReferenceExpression(newExchangeItems));
            this.setMultiplicityRange(functionPort, SysmlFactory.eINSTANCE.createLiteralInteger(), SysmlFactory.eINSTANCE.createLiteralInfinity());
        }
    }

    private void setMultiplicityRange(Type type, LiteralExpression lowerBound, LiteralExpression higherBound) {
        Optional.ofNullable(type.getMultiplicity()).ifPresent(this.commonDeletionService::delete);
        var multiplicity = SysmlFactory.eINSTANCE.createMultiplicityRange();
        var membership = SysmlFactory.eINSTANCE.createOwningMembership();
        membership.getOwnedRelatedElement().add(multiplicity);
        type.getOwnedRelationship().add(membership);
        this.metamodelMutationElementService.addChildInParent(multiplicity, lowerBound);
        this.metamodelMutationElementService.addChildInParent(multiplicity, higherBound);
    }

    private void deleteFunctionPortExchangeItemsReference(Usage functionPort) {
        // delete all features referencing interfaces
        // (these references are pure sysml, they do not have a name)
        functionPort.getOwnedRelationship().stream()
                .filter(FeatureValue.class::isInstance)
                .map(FeatureValue.class::cast)
                .filter(featureValue -> this.commonQueryService.areInterfacesExchangeItems(functionPort, this.commonQueryService.extractAllFeatures(featureValue.getValue())))
                .toList()
                .forEach(this.commonDeletionService::delete);
    }
}
