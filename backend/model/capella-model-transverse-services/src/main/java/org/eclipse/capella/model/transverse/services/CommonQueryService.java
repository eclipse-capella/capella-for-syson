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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EEnumLiteral;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.EStructuralFeature.Setting;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.syson.model.services.aql.ModelQueryAQLService;
import org.eclipse.syson.services.UtilService;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.AllocationUsage;
import org.eclipse.syson.sysml.ConnectorAsUsage;
import org.eclipse.syson.sysml.Documentation;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.EndFeatureMembership;
import org.eclipse.syson.sysml.EnumerationDefinition;
import org.eclipse.syson.sysml.EnumerationUsage;
import org.eclipse.syson.sysml.Expression;
import org.eclipse.syson.sysml.Feature;
import org.eclipse.syson.sysml.FeatureChainExpression;
import org.eclipse.syson.sysml.FeatureChaining;
import org.eclipse.syson.sysml.FeatureDirectionKind;
import org.eclipse.syson.sysml.FeatureReferenceExpression;
import org.eclipse.syson.sysml.FeatureValue;
import org.eclipse.syson.sysml.FlowEnd;
import org.eclipse.syson.sysml.FlowUsage;
import org.eclipse.syson.sysml.InterfaceUsage;
import org.eclipse.syson.sysml.ItemUsage;
import org.eclipse.syson.sysml.LiteralBoolean;
import org.eclipse.syson.sysml.Membership;
import org.eclipse.syson.sysml.MetadataUsage;
import org.eclipse.syson.sysml.Namespace;
import org.eclipse.syson.sysml.OccurrenceUsage;
import org.eclipse.syson.sysml.OperatorExpression;
import org.eclipse.syson.sysml.Package;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.PerformActionUsage;
import org.eclipse.syson.sysml.PortUsage;
import org.eclipse.syson.sysml.Redefinition;
import org.eclipse.syson.sysml.ReferenceSubsetting;
import org.eclipse.syson.sysml.ReferenceUsage;
import org.eclipse.syson.sysml.RequirementUsage;
import org.eclipse.syson.sysml.Subsetting;
import org.eclipse.syson.sysml.SysmlPackage;
import org.eclipse.syson.sysml.Usage;
import org.eclipse.syson.sysml.metamodel.helper.EMFUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common semantic element query service.
 *
 * @author frouene
 */
public class CommonQueryService {

    public static final String PATH_SEPARATOR = "::";

    public static final String ARCADIA_PREFIX = "Arcadia" + PATH_SEPARATOR;

    public static final String ARCADIA_ELEMENT = "ArcadiaElement";

    public static final String ARCADIA_ALLOCATED_FUNCTIONS = "allocatedFunctions";

    public static final String ARCADIA_ALLOCATED_FUNCTION_PORTS = "allocatedFunctionPorts";

    public static final String ARCADIA_ALLOCATED_EXCHANGE_ITEMS = "allocatedExchangeItems";

    public static final String ARCADIA_ALLOCATED_FUNCTIONAL_EXCHANGES = "allocatedFunctionalExchanges";

    public static final String ARCADIA_EXCHANGED_ITEMS = "exchangedItems";

    public static final String ARCADIA_COMPONENT = "Component";

    public static final String ARCADIA_NODE_COMPONENT = "NodeComponent";

    public static final String ARCADIA_BEHAVIOR_COMPONENT = "BehaviorComponent";

    public static final String ARCADIA_CAPABILITY = "Capability";

    public static final String ARCADIA_EXPLOITED_CAPABILITIES = "exploitedCapabilities";

    public static final String ARCADIA_MISSION = "Mission";

    public static final String ARCADIA_ACTOR = "Actor";

    public static final String ARCADIA_FUNCTION = "Function";

    public static final String ARCADIA_COMPONENT_PORT = "ComponentPort";

    public static final String ARCADIA_COMPONENT_EXCHANGE = "ComponentExchange";

    public static final String ARCADIA_FUNCTIONAL_EXCHANGE = "FunctionalExchange";

    public static final String ARCADIA_FUNCTIONAL_CHAIN = "FunctionalChain";

    public static final String ARCADIA_EXCHANGE_ITEM = "ExchangeItem";

    public static final String ARCADIA_INVOLVED_COMPONENTS = "involvedComponents";

    public static final String ARCADIA_INVOLVED_FUNCTIONAL_EXCHANGES = "involvedFunctionalExchanges";

    public static final String ARCADIA_INVOLVED_FUNCTIONS = "involvedFunctions";

    public static final String ARCADIA_REFERENCED_FUNCTIONAL_CHAINS = "referencedFunctionalChains";

    public static final String ARCADIA_REALIZATION = "Realization";

    public static final String ARCADIA_REALIZED = "realized";

    public static final String ARCADIA_REALIZING = "realizing";

    public static final String ARCADIA_EXCHANGE_ALLOCATION = "ExchangeAllocation";

    public static final String REQUIREMENT = "Requirement";

    public static final String ARCADIA_IS_ACTOR = "isActor";

    public static final String ARCADIA_IS_HUMAN = "isHuman";

    public static final String ARCADIA_DESCRIPTION = "description";

    public static final String ARCADIA_SOURCE = "source";

    public static final String ARCADIA_TARGET = "target";

    public static final String MODELING_METADATA_STATUS_INFO = "ModelingMetadata::StatusInfo";

    public static final String MODELING_METADATA_STATUS_KIND = "ModelingMetadata::StatusKind";

    public static final String STRUCTURE_PACKAGE = "Structure";

    public static final String CAPABILITIES_PACKAGE = "Capabilities";

    public static final String FUNCTIONS_PACKAGE = "Functions";

    public static final String FUNCTION_PACKAGE = "FunctionPackage";

    public static final String PACKAGE = "Package";

    public static final String DATA_PACKAGE = "Data";

    public static final String INTERFACES_PACKAGE = "Interfaces";

    public static final String REQUIREMENTS_PACKAGE = "Requirements";

    public static final String STATUS = "status";

    public static final String STATUS_KIND = "StatusKind";

    private final Logger logger = LoggerFactory.getLogger(CommonQueryService.class);

    private final ModelQueryAQLService modelQueryAQLService;

    private final UtilService utilService;

    private final TypeQueryService typeQueryService;

    public CommonQueryService() {
        this.modelQueryAQLService = new ModelQueryAQLService();
        this.utilService = new UtilService();
        this.typeQueryService = new TypeQueryService();
    }

    /**
     * Returns the features at the opposite end of directed binary connectors involving the given feature.
     *
     * @param feature
     *         the feature for which connected features are requested
     * @return the distinct opposite features, excluding invalid connectors and self-loops
     */
    public List<Feature> getOppositeConnectedFeatures(Feature feature) {
        return EMFUtils.getInverse(feature).stream()
                .map(Setting::getEObject)
                .map(inverse -> EMFUtils.getFirstAncestor(ConnectorAsUsage.class, inverse, null))
                .flatMap(Optional::stream)
                .distinct()
                .map(connector -> this.getOppositeConnectorEnd(connector, feature))
                .flatMap(Optional::stream)
                .distinct()
                .toList();
    }

    private Optional<Feature> getOppositeConnectorEnd(ConnectorAsUsage connector, Feature feature) {
        var connectorEnds = connector.getConnectorEnd().stream()
                .map(this::resolveConnectorEnd)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Optional<Feature> oppositeEnd = Optional.empty();
        if (connectorEnds.size() == 2 && connectorEnds.contains(feature)
                && connectorEnds.stream().allMatch(feat -> FeatureDirectionKind.IN.equals(feat.getDirection()) || FeatureDirectionKind.OUT.equals(feat.getDirection()))) {
            oppositeEnd = connectorEnds.stream()
                    .filter(connectorEnd -> !Objects.equals(connectorEnd, feature))
                    .findFirst();
        }
        return oppositeEnd;
    }

    private Feature resolveConnectorEnd(Feature connectorEnd) {
        return Optional.ofNullable(connectorEnd)
                .map(Feature::getOwnedReferenceSubsetting)
                .map(ReferenceSubsetting::getReferencedFeature)
                .map(Feature::getFeatureTarget)
                .orElse(null);
    }

    public Boolean isArcadiaElement(EObject eObject) {
        // We want to exclude MetadataUsage who are not an Arcadia Element but are used to type them.
        if (eObject instanceof Feature feature && !(feature instanceof MetadataUsage)) {
            return this.getArcadiaType(feature).isPresent();
        }
        return false;
    }

    public Optional<String> getArcadiaType(EObject eObject) {
        if (eObject instanceof Feature feature) {
            return this.typeQueryService.getType(feature).filter(name -> name.startsWith(ARCADIA_PREFIX));
        }
        return Optional.empty();
    }

    public List<Feature> getTarget(ConnectorAsUsage connector) {
        return connector.getTargetFeature().stream()
                .filter(Objects::nonNull)
                .map(Feature::getFeatureTarget)
                .toList();
    }

    public Predicate<? super Feature> isTypedWith(String qualifiedName) {
        return element -> qualifiedName != null && this.typeQueryService.getType(element).filter(qualifiedName::equals).isPresent();
    }

    public Feature getSource(ConnectorAsUsage connectorAsUsage) {
        Feature sourceFeature = connectorAsUsage.getSourceFeature();
        if (sourceFeature != null) {
            return sourceFeature.getFeatureTarget();
        }
        return null;
    }

    public Optional<ArcadiaEngineeringPerspective> getArcadiaPerspective(Element element) {
        return this.getArcadiaPerspectivePackage(element).map(Element::getDeclaredName).flatMap(ArcadiaEngineeringPerspective::fromLabel);
    }

    /**
     * Returns the Owning Perspective Package for the given Element (Logical Architecture, Physical Architecture etc.).
     *
     * @param element
     *            the SysML element to retrieve the parent Perspective package.
     * @return an Optional containing the package if found.
     */
    public Optional<Package> getArcadiaPerspectivePackage(Element element) {
        Optional<Package> optionalPackage = Optional.empty();
        if (element instanceof Package pack && this.isArcadiaPerspectivePackage(pack)) {
            optionalPackage = Optional.of(pack);
        } else if (element != null) {
            EObject eContainer = element.eContainer();
            if (eContainer instanceof Package parentPack && this.isArcadiaPerspectivePackage(parentPack)) {
                optionalPackage = Optional.of(parentPack);
            } else if (eContainer instanceof Element parentElement) {
                optionalPackage = this.getArcadiaPerspectivePackage(parentElement);
            }
        }
        return optionalPackage;
    }

    /**
     * Returns the package for the given perspective in the resource containing the context element.
     *
     * @param context
     *         a non-null element of the model in which to search
     * @param perspective
     *         the non-null perspective to retrieve
     * @return an optional containing the perspective package if it exists
     */
    public Optional<Package> getArcadiaPerspectivePackage(Element context, ArcadiaEngineeringPerspective perspective) {
        return this.getAllReachableInResource(context, SysmlPackage.eINSTANCE.getPackage()).stream()
                .filter(Package.class::isInstance)
                .map(Package.class::cast)
                .filter(pack -> Objects.equals(pack.getDeclaredName(), perspective.getLabel()))
                .findFirst();
    }

    /**
     * Returns the sub package with the given name for the given perspective in the resource containing the context element.
     *
     * @param context
     *         an element of the model in which to search
     * @param perspective
     *         the perspective to retrieve
     * @param subPackageName
     *         the name of the search package (e.g. Functions)
     * @return an optional containing the searched package if it exists
     */
    public Optional<Package> getArcadiaPerspectiveSubPackage(Element context, ArcadiaEngineeringPerspective perspective, String subPackageName) {
        return this.getArcadiaPerspectivePackage(context, perspective)
                .flatMap(parent -> parent.getOwnedMember().stream()
                        .filter(Package.class::isInstance)
                        .map(Package.class::cast)
                        .filter(pack -> Objects.equals(pack.getDeclaredName(), subPackageName))
                        .findFirst());
    }

    private boolean isArcadiaPerspectivePackage(Package parentPkg) {
        return ArcadiaEngineeringPerspective.fromLabel(parentPkg.getDeclaredName()).isPresent();
    }

    /**
     * Rely on SysON UtilService#getAllReachable but restricted to the same resource.
     *
     * @param eObject
     *            the eObject in the resource to look for.
     * @param type
     *            the searched {@link EClass}
     * @return the reachable objects.
     */
    public List<EObject> getAllReachableInResource(EObject eObject, EClass type) {
        List<EObject> allReachable = this.utilService.getAllReachable(eObject, type);
        return allReachable.stream().filter(element -> eObject.eResource() == element.eResource()).toList();
    }

    public Optional<Expression> getFeatureReferenceExpression(Usage usage, String referenceName) {
        return usage.getNestedUsage().stream().filter(nestedUsage -> referenceName.equals(nestedUsage.getName()))
                .map(Usage::getOwnedMember)
                .flatMap(List::stream)
                .filter(Expression.class::isInstance)
                .map(Expression.class::cast)
                .findFirst();
    }

    /**
     * Provides the values for the given reference on the given usage.
     *
     * @param usage
     *            the Usage.
     * @param referenceName
     *            the reference name in the Arcadia Lib.
     * @return the list of values.
     */
    public List<Feature> getFeatureReferenceValue(Usage usage, String referenceName) {
        var optionalExpression = this.getFeatureReferenceExpression(usage, referenceName);
        if (optionalExpression.isPresent()) {
            return this.extractAllFeatures(optionalExpression.get());
        }
        return List.of();
    }

    public List<Feature> extractAllFeatures(Expression expression) {
        List<Feature> features = new ArrayList<>();

        if (expression instanceof FeatureReferenceExpression featureReferenceExpression) {
            features.add(featureReferenceExpression.getReferent());
        }
        else if (expression instanceof FeatureChainExpression featureChainExpression) {
            features.add(featureChainExpression.getTargetFeature());
        }
        else if (expression instanceof OperatorExpression operatorExpression) {
            // Recurse through all arguments of the operator (e.g., the elements in [fx1, fx2])
            for (Expression arg : operatorExpression.getArgument()) {
                features.addAll(this.extractAllFeatures(arg));
            }
        }
        return features;
    }

    public List<EEnumLiteral> getExchangeItemEnumLiterals(Element element, String eAttributeName) {
        EStructuralFeature eStructuralFeature = element.eClass().getEStructuralFeature(eAttributeName);
        List<EEnumLiteral> candidates = new ArrayList<>();
        if (eStructuralFeature instanceof EAttribute eAttribute
                && eAttribute.getEAttributeType() instanceof EEnum eEnum) {
            List<EEnumLiteral> eLiterals = eEnum.getELiterals().stream().filter(enumLiteral -> !enumLiteral.getLiteral().equals(FeatureDirectionKind.INOUT.getLiteral())).toList();
            candidates.addAll(eLiterals);
        }
        return candidates;
    }

    public boolean isStatusInfo(Usage usage) {
        return this.isTypedWith(MODELING_METADATA_STATUS_INFO).test(usage);
    }

    /**
     * Retrieve the status element associated with the given feature.
     *
     * @param feature
     *         the {@link Feature} to inspect.
     * @return the status {@link Element} if found, otherwise null.
     */
    public Element getStatus(Feature feature) {
        return feature.getOwnedElement().stream()
                .filter(MetadataUsage.class::isInstance)
                .map(MetadataUsage.class::cast)
                .filter(this::isStatusInfo)
                .flatMap(metadataUsage -> this.getFeatureReferenceValue(metadataUsage, STATUS).stream())
                .findFirst()
                .orElse(null);
    }

    public String getStatusStringValue(Usage usage) {
        var element = this.getStatus(usage);
        return Optional.ofNullable(element).map(Element::getDeclaredName).orElse("");
    }

    /**
     * Returns the status kind enumerations.
     * <p>
     * This method expects {@code element} to be any object in a {@link ResourceSet} containing the Arcadia library. The object itself is simply used to access the resource set.
     *
     * @param namespace
     *         the contextual namespace
     * @return the list of status kind enumerations.
     */
    public List<EnumerationUsage> getStatusKindEnum(Namespace namespace) {
        // resolve "ModelingMetadata::StatusKind"
        List<EnumerationUsage> result = new ArrayList<>();
        Optional<EnumerationDefinition> optionalStatusKindEnumerationDefinition = Optional.ofNullable(namespace.resolve(MODELING_METADATA_STATUS_KIND))
                .map(Membership::getMemberElement)
                .filter(EnumerationDefinition.class::isInstance)
                .map(EnumerationDefinition.class::cast);

        if (optionalStatusKindEnumerationDefinition.isPresent()) {
            result = optionalStatusKindEnumerationDefinition.get().getEnumeratedValue();
        } else {
            this.logger.atWarn()
                    .setMessage("Cannot find enumeration definition {}")
                    .addArgument(MODELING_METADATA_STATUS_KIND)
                    .addKeyValue("namespaceId", namespace.getElementId())
                    .log();
        }
        return result;
    }

    /**
     * Returns the status kind enumeration literals.
     * <p>
     * This method expects {@code element} to be any object in a {@link ResourceSet} containing the Arcadia library. The object itself is simply used to access the resource set.
     *
     * @param namespace
     *         the contextual namespace
     * @return the list of status kind enumeration literals.
     */
    public List<String> getStatusKindEnumLiterals(Namespace namespace) {
        return this.getStatusKindEnum(namespace)
                .stream()
                .map(EnumerationUsage::getDeclaredName)
                .toList();
    }

    public String getArcadiaElementName(EObject eObject) {
        if (eObject instanceof Usage usage) {
            return usage.getName();
        }
        return null;
    }

    public String getArcadiaElementDescription(EObject eObject) {
        return Optional.ofNullable(eObject)
                .filter(Element.class::isInstance)
                .map(Element.class::cast)
                .map(Element::getDocumentation)
                .stream()
                .flatMap(List::stream)
                .filter(documentation -> ARCADIA_DESCRIPTION.equals(documentation.getDeclaredName()))
                .findFirst()
                .map(Documentation::getBody)
                .orElse("");
    }

    public Boolean isRequirement(EObject eObject) {
        return eObject instanceof RequirementUsage;
    }

    public Boolean isComponent(EObject eObject) {
        if (eObject instanceof PartUsage partUsage) {
            return this.checkType(partUsage, ARCADIA_PREFIX + ARCADIA_COMPONENT);
        }
        return false;
    }


    public boolean isBehaviorComponent(EObject eObject) {
        if (eObject instanceof PartUsage partUsage) {
            return this.checkType(partUsage, ARCADIA_PREFIX + ARCADIA_BEHAVIOR_COMPONENT);
        }
        return false;
    }

    public boolean isNodeComponent(EObject eObject) {
        if (eObject instanceof PartUsage partUsage) {
            return this.checkType(partUsage, ARCADIA_PREFIX + ARCADIA_NODE_COMPONENT);
        }
        return false;
    }

    public boolean isMission(EObject eObject) {
        return eObject instanceof OccurrenceUsage occurrenceUsage
                && this.checkType(occurrenceUsage, ARCADIA_PREFIX + ARCADIA_MISSION);
    }

    public Boolean isCapability(EObject eObject) {
        return eObject instanceof OccurrenceUsage occurrenceUsage
                && this.checkType(occurrenceUsage, ARCADIA_PREFIX + ARCADIA_CAPABILITY);
    }

    public Boolean isComponentExchange(EObject eObject) {
        if (eObject instanceof InterfaceUsage interfaceUsage) {
            return this.checkType(interfaceUsage, ARCADIA_PREFIX + ARCADIA_COMPONENT_EXCHANGE);
        }
        return false;
    }

    public Boolean isComponentPort(EObject eObject) {
        if (eObject instanceof PortUsage portUsage) {
            return this.checkType(portUsage, ARCADIA_PREFIX + ARCADIA_COMPONENT_PORT);
        }
        return false;
    }

    public Boolean isExchangeItem(EObject eObject) {
        if (eObject instanceof Usage usage) {
            return this.checkType(usage, ARCADIA_PREFIX + ARCADIA_EXCHANGE_ITEM);
        }
        return false;
    }

    public Boolean isFunctionalExchange(EObject eObject) {
        if (eObject instanceof FlowUsage flowUsage) {
            return this.checkType(flowUsage, ARCADIA_PREFIX + ARCADIA_FUNCTIONAL_EXCHANGE);
        }
        return false;
    }

    public Boolean isFunctionPort(EObject eObject) {
        if (eObject instanceof Usage usage) {
            var parent = usage.getOwningUsage();
            return this.isExchangeItem(usage) && this.isFunction(parent);
        }
        return false;
    }

    public Boolean isFunction(EObject eObject) {
        if (eObject instanceof ActionUsage actionUsage) {
            return this.checkType(actionUsage, ARCADIA_PREFIX + ARCADIA_FUNCTION);
        }
        return false;
    }

    public Boolean isFunctionalChain(EObject eObject) {
        if (eObject instanceof ActionUsage actionUsage) {
            return this.checkType(actionUsage, ARCADIA_PREFIX + ARCADIA_FUNCTIONAL_CHAIN);
        }
        return false;
    }

    public Boolean checkType(Feature feature, String expectedType) {
        return this.isTypedWith(expectedType).test(feature);
    }

    public boolean isStructurePackage(Object element) {
        return element instanceof Package packageElt
                && STRUCTURE_PACKAGE.equals(packageElt.getDeclaredName());
    }

    public boolean isStructureSubPackage(Element element) {
        return element instanceof Package
                && this.getStructurePackage(element)
                    .filter(root -> root != element && EcoreUtil.isAncestor(root, element))
                    .isPresent();
    }

    /**
     * Checks whether {@code element} belongs to {@code perspective}.
     * <p>
     * This method checks if the provided {@code element} is directly or indirectly contaiuned in the provided {@code perspective}.
     *
     * @param element
     *         the element to check
     * @param perspective
     *         the perspective to check
     * @return {@code true} if the element belongs to the perspective, {@code false} otherwise
     */
    public boolean isInPerspective(Element element, ArcadiaEngineeringPerspective perspective) {
        return this.getArcadiaPerspective(element)
                .filter(perspective::equals)
                .isPresent();
    }

    public boolean isCapabilitiesPackage(Object element) {
        return element instanceof Package packageElt
                && CAPABILITIES_PACKAGE.equals(packageElt.getDeclaredName());
    }

    public boolean isCapabilitiesSubPackage(Element element) {
        return element instanceof Package && this.getArcadiaPerspectiveOwnedPackage(element, CAPABILITIES_PACKAGE)
                .filter(root -> root != element && EcoreUtil.isAncestor(root, element)).isPresent();
    }

    public boolean isFunctionsPackage(Object element) {
        return element instanceof Package packageElt
                && FUNCTIONS_PACKAGE.equals(packageElt.getDeclaredName());
    }

    public boolean isFunctionSubPackage(Element element) {
        return element instanceof Package && this.getFunctionsPackage(element)
                .filter(root -> root != element && EcoreUtil.isAncestor(root, element)).isPresent();
    }

    public boolean isDataPackage(Object element) {
        return element instanceof Package packageElt
                && DATA_PACKAGE.equals(packageElt.getDeclaredName());
    }

    public boolean isDataSubPackage(Element element) {
        return element instanceof Package && this.getArcadiaPerspectiveOwnedPackage(element, DATA_PACKAGE)
                .filter(root -> root != element && EcoreUtil.isAncestor(root, element)).isPresent();
    }

    public boolean isInterfacesPackage(Object element) {
        return element instanceof Package packageElt
                && INTERFACES_PACKAGE.equals(packageElt.getDeclaredName());
    }

    public boolean isInterfacesSubPackage(Element element) {
        return element instanceof Package && this.getArcadiaPerspectiveOwnedPackage(element, INTERFACES_PACKAGE)
                .filter(root -> root != element && EcoreUtil.isAncestor(root, element)).isPresent();
    }

    public boolean isRequirementsPackage(Object element) {
        return element instanceof Package packageElt
                && REQUIREMENTS_PACKAGE.equals(packageElt.getDeclaredName());
    }

    public boolean isRequirementsSubPackage(Element element) {
        return element instanceof Package && this.getArcadiaPerspectiveOwnedPackage(element, REQUIREMENTS_PACKAGE)
                .filter(root -> root != element && EcoreUtil.isAncestor(root, element)).isPresent();
    }

    /**
     * Checks if the given element is a Package (but not one of the special Arcadia packages like Structure, Functions, Requirements).
     */
    public boolean isUserPackage(Object element) {
        if (element instanceof Package packageElt) {
            String name = packageElt.getDeclaredName();
            return name != null
                    && !STRUCTURE_PACKAGE.equals(name)
                    && !FUNCTIONS_PACKAGE.equals(name)
                    && !REQUIREMENTS_PACKAGE.equals(name);
        }
        return false;
    }

    /**
     * Get the formatted label for a Requirement header.
     * Format: "id - name" with fallbacks:
     * - If no id and name is empty/default: "Requirement"
     * - If name is empty/default but id exists: just the id
     * - Otherwise: "id - name"
     */
    public String getRequirementLabel(RequirementUsage requirement) {
        String reqId = requirement.getReqId();
        String name = requirement.getName();

        boolean hasId = reqId != null && !reqId.isBlank();
        boolean hasName = name != null && !name.isBlank() && !this.isDefaultRequirementName(name);

        String result;
        if (!hasId && !hasName) {
            result = "Requirement";
        } else if (hasId && !hasName) {
            result = reqId;
        } else if (!hasId && hasName) {
            result = name;
        } else {
            result = reqId + " - " + name;
        }
        return result;
    }

    /**
     * Get the requirement text (the "shall" statement).
     */
    public String getRequirementText(RequirementUsage requirement) {
        var textList = requirement.getText();
        if (textList != null && !textList.isEmpty()) {
            return String.join(" ", textList);
        }
        return "";
    }

    private boolean isDefaultRequirementName(String name) {
        if (name == null) {
            return true;
        }
        String lower = name.toLowerCase().trim();
        return lower.equals("requirement") || lower.matches("requirement\\s*\\d+");
    }

    public Boolean isComponentActor(EObject eObject) {
        if (eObject instanceof PartUsage partUsage) {
            return this.isActor().test(partUsage);
        }
        return false;
    }

    public Boolean isComponentHumanActor(EObject eObject) {
        if (eObject instanceof PartUsage partUsage) {
            return this.isActor().test(partUsage) && this.isHuman().test(partUsage);
        }
        return false;
    }

    public Boolean isNotComponentHumanActor(EObject eObject) {
        return !this.isComponentHumanActor(eObject);
    }

    public Boolean getHumanCheckboxValue(EObject eObject) {
        if (eObject instanceof PartUsage partUsage) {
            return this.isHuman().test(partUsage);
        }
        return false;
    }

    private Predicate<PartUsage> isActor() {
        return partUsage -> partUsage.getNestedReference().stream().anyMatch(attr -> ARCADIA_IS_ACTOR.equals(attr.getName())
                && attr.getOwnedMember()
                .stream()
                .findFirst()
                .filter(LiteralBoolean.class::isInstance)
                .map(LiteralBoolean.class::cast)
                .map(LiteralBoolean::isValue)
                .orElse(false));
    }

    private Predicate<PartUsage> isHuman() {
        return partUsage -> partUsage.getNestedReference().stream().anyMatch(attr -> ARCADIA_IS_HUMAN.equals(attr.getName())
                && attr.getOwnedMember()
                .stream()
                .findFirst()
                .filter(LiteralBoolean.class::isInstance)
                .map(LiteralBoolean.class::cast)
                .map(LiteralBoolean::isValue)
                .orElse(false));
    }

    public List<FlowUsage> getFunctionalExchanges(EObject eObject) {
        return this.typeQueryService.getElements(eObject, SysmlPackage.eINSTANCE.getFlowUsage(), ARCADIA_PREFIX + ARCADIA_FUNCTIONAL_EXCHANGE).stream()
                .map(FlowUsage.class::cast)
                .toList();
    }

    public List<AllocationUsage> getExchangeAllocations(InterfaceUsage componentExchange) {
        return componentExchange.getOwnedElement().stream()
                .filter(AllocationUsage.class::isInstance)
                .map(AllocationUsage.class::cast)
                .filter(allocation -> this.checkType(allocation, ARCADIA_PREFIX + ARCADIA_EXCHANGE_ALLOCATION))
                .filter(allocation -> Objects.equals(this.modelQueryAQLService.getTargetAllocateEdge(allocation), componentExchange))
                .toList();
    }

    public List<FlowUsage> getAllocatedFunctionalExchanges(InterfaceUsage componentExchange) {
        return this.getExchangeAllocations(componentExchange).stream()
                .map(this.modelQueryAQLService::getSourceAllocateEdge)
                .filter(FlowUsage.class::isInstance)
                .map(FlowUsage.class::cast)
                .filter(this::isFunctionalExchange)
                .distinct()
                .toList();
    }

    public Element getFunctionalExchangeSource(FlowUsage functionalExchange) {
        return this.modelQueryAQLService.getSourceFlowUsageEdge(functionalExchange);
    }

    public ActionUsage getFunctionalExchangeSourceFunction(FlowUsage flowUsage) {
        return Optional.ofNullable(this.getFunctionalExchangeSource(flowUsage))
                .map(Element::getOwner)
                .filter(this::isFunction)
                .map(ActionUsage.class::cast)
                .orElse(null);
    }

    public Element getFunctionalExchangeTarget(FlowUsage functionalExchange) {
        return this.modelQueryAQLService.getTargetFlowUsageEdge(functionalExchange);
    }

    public ActionUsage getFunctionalExchangeTargetFunction(FlowUsage flowUsage) {
        return Optional.ofNullable(this.getFunctionalExchangeTarget(flowUsage))
                .map(Element::getOwner)
                .filter(this::isFunction)
                .map(ActionUsage.class::cast)
                .orElse(null);
    }

    public List<FlowUsage> getIncomingFunctionalExchanges(ActionUsage function) {
        List<FlowUsage> result = List.of();
        if (this.isFunction(function)) {
            List<FlowUsage> functionalExchanges = this.getFunctionalExchanges(function);
            result = functionalExchanges.stream()
                    .filter(functionalExchange -> Objects.equals(this.getFunctionalExchangeTargetFunction(functionalExchange), function))
                    .toList();
        }

        return result;
    }

    public List<FlowUsage> getOutgoingFunctionalExchanges(ActionUsage function) {
        List<FlowUsage> result = List.of();
        if (this.isFunction(function)) {
            List<FlowUsage> functionalExchanges = this.getFunctionalExchanges(function);
            result = functionalExchanges.stream()
                    .filter(functionalExchange -> Objects.equals(this.getFunctionalExchangeSourceFunction(functionalExchange), function))
                    .toList();
        }

        return result;
    }

    public List<ItemUsage> getFunctionalExchangePayload(FlowUsage flowUsage) {
        return Optional.ofNullable(flowUsage.getPayloadFeature())
                .map(this.utilService::getValuation)
                .map(FeatureValue::getValue)
                .stream()
                .flatMap(value -> this.extractAllFeatures(value).stream())
                .filter(ItemUsage.class::isInstance)
                .map(ItemUsage.class::cast)
                .toList();
    }

    public List<Element> getDescendants(Element element, Predicate<EObject> predicate) {
        var descendants = new ArrayList<Element>();
        this.collectDescendants(element, predicate, descendants);
        return descendants;
    }

    private void collectDescendants(Element element, Predicate<EObject> predicate, List<Element> descendants) {
        element.getOwnedElement().forEach(child -> {
            if (predicate.test(child)) {
                descendants.add(child);
            }
            this.collectDescendants(child, predicate, descendants);
        });
    }

    public List<ActionUsage> getFunctions(EObject eObject) {
        return this.typeQueryService.getElements(eObject, SysmlPackage.eINSTANCE.getActionUsage(), ARCADIA_PREFIX + ARCADIA_FUNCTION).stream()
                .map(ActionUsage.class::cast)
                .toList();
    }

    public List<Feature> getFunctionPorts(EObject eObject) {
        if (eObject instanceof ActionUsage actionUsage) {
            return actionUsage.getParameter().stream().toList();
        }
        return List.of();
    }

    public List<ActionUsage> getSubFunctions(Element parent) {
        List<ActionUsage> result = List.of();
        if (parent instanceof Package packageElement) {
            result = packageElement.getMember().stream()
                    .filter(this::isFunction)
                    .map(ActionUsage.class::cast)
                    .toList();
        } else if (this.isFunction(parent)) {
            result = ((ActionUsage) parent).getNestedAction().stream()
                    .filter(this::isFunction)
                    .toList();
        }
        return result;
    }

    public Set<ActionUsage> getSubFunctionsRecursively(Element parent) {
        Set<ActionUsage> result = new LinkedHashSet<>();
        return this.getSubFunctionsRecursively(parent, result);
    }

    private Set<ActionUsage> getSubFunctionsRecursively(Element parent, Set<ActionUsage> result) {
        for (ActionUsage subFunction : this.getSubFunctions(parent)) {
            if (result.add(subFunction)) {
                this.getSubFunctionsRecursively(subFunction, result);
            }
        }
        return result;
    }



    /**
     * Retrieve the parent functions of the given function.
     *
     * @param eObject
     *         the candidate {@link EObject}.
     * @return the list of parent {@link ActionUsage} instances.
     */
    private List<ActionUsage> getParentFunctions(EObject eObject) {
        if (!(eObject instanceof ActionUsage actionUsage)) {
            return List.of();
        }

        URI targetUri = EcoreUtil.getURI(actionUsage);

        return this.getFunctions(actionUsage).stream()
                .filter(Objects::nonNull)
                .filter(candidate -> candidate != actionUsage)
                .filter(candidate -> this.getSubFunctions(candidate).stream()
                        .anyMatch(sub -> sub == actionUsage
                                || (targetUri != null && targetUri.equals(EcoreUtil.getURI(sub)))))
                .toList();
    }

    /**
     * Retrieve the first parent function of the given function, if any.
     *
     * @param eObject
     *         the candidate {@link EObject}.
     * @return an {@link Optional} containing the first parent function if found, otherwise an empty {@link Optional}.
     */
    public Optional<ActionUsage> getParentFunction(EObject eObject) {
        return this.getParentFunctions(eObject).stream().findFirst();
    }

    /**
     * Retrieves the parent function for use as a diagram edge endpoint.
     *
     * @param eObject
     *         the child function.
     * @return the parent function, or {@code null} when the function has no parent.
     */
    public ActionUsage getParentFunctionElement(EObject eObject) {
        return this.getParentFunction(eObject).orElse(null);
    }

    public List<ActionUsage> getFunctionalChains(EObject eObject) {
        return this.typeQueryService.getElements(eObject, SysmlPackage.eINSTANCE.getActionUsage(), ARCADIA_PREFIX + ARCADIA_FUNCTIONAL_CHAIN).stream()
                .map(ActionUsage.class::cast)
                .toList();
    }

    public List<ActionUsage> getFunctionalChainsImpliedIn(FlowUsage functionalExchange) {
        List<ActionUsage> functionalChains = this.getFunctionalChains(functionalExchange);
        return functionalChains.stream()
                .filter(functionalChain -> this.getInvolvedFunctionalExchanges(functionalChain).contains(functionalExchange))
                .toList();
    }

    public List<ActionUsage> getFunctionalChainsImpliedIn(ActionUsage function) {
        List<ActionUsage> functionalChains = this.getFunctionalChains(function);
        return functionalChains.stream()
                .filter(functionalChain -> this.getInvolvedFunctions(functionalChain).contains(function))
                .toList();
    }

    public List<ActionUsage> getInvolvedFunctions(ActionUsage functionalChain) {
        return this.getInvolvedFunctionPerformActions(functionalChain).stream()
                .map(this::getPerformedAction)
                .flatMap(Optional::stream)
                .filter(this::isFunction)
                .distinct()
                .toList();
    }

    /**
     * Returns the performances subsetting the involvedFunctions role (the links between a function chain and its involved functions).
     *
     * @param functionalChain
     *            The owner of the involvement links
     * @return The functions involved in the functional chain
     */
    public List<PerformActionUsage> getInvolvedFunctionPerformActions(ActionUsage functionalChain) {
        String roleQualifiedName = ARCADIA_PREFIX + ARCADIA_FUNCTIONAL_CHAIN + PATH_SEPARATOR + ARCADIA_INVOLVED_FUNCTIONS;
        return Optional.ofNullable(functionalChain)
                .filter(this::isFunctionalChain)
                .stream()
                .flatMap(chain -> chain.getOwnedFeature().stream())
                .filter(PerformActionUsage.class::isInstance)
                .map(PerformActionUsage.class::cast)
                .filter(performance -> performance.getOwnedSubsetting().stream()
                        .map(Subsetting::getSubsettedFeature)
                        .filter(Objects::nonNull)
                        .anyMatch(feature -> roleQualifiedName.equals(feature.getQualifiedName())))
                .toList();
    }

    public List<FlowUsage> getInvolvedFunctionalExchanges(ActionUsage actionUsage) {
        List<Feature> features = this.getFeatureReferenceValue(actionUsage, ARCADIA_INVOLVED_FUNCTIONAL_EXCHANGES);
        return features.stream().filter(FlowUsage.class::isInstance).map(FlowUsage.class::cast).toList();
    }

    public List<InterfaceUsage> getComponentExchanges(EObject eObject) {
        var allPartUsage = this.getAllReachableInResource(eObject, SysmlPackage.eINSTANCE.getInterfaceUsage());
        return allPartUsage.stream()
                .filter(this::isComponentExchange)
                .map(InterfaceUsage.class::cast)
                .toList();
    }

    public PortUsage getComponentExchangeSource(InterfaceUsage interfaceUsage) {
        return Optional.ofNullable(this.modelQueryAQLService.getConnectorSource(interfaceUsage))
                .filter(this::isComponentPort)
                .map(PortUsage.class::cast)
                .orElse(null);
    }

    public PortUsage getComponentExchangeTarget(InterfaceUsage interfaceUsage) {
        return Optional.ofNullable(this.modelQueryAQLService.getConnectorTarget(interfaceUsage))
                .flatMap(targets -> targets.stream().findFirst())
                .filter(this::isComponentPort)
                .map(PortUsage.class::cast)
                .orElse(null);
    }

    public List<PortUsage> getComponentPorts(EObject eObject) {
        List<PortUsage> portUsages = List.of();
        if (eObject instanceof PartUsage partUsage) {
            portUsages = partUsage.getNestedPort().stream()
                    .filter(this.isTypedWith(ARCADIA_PREFIX + ARCADIA_COMPONENT_PORT))
                    .toList();
        }
        return portUsages;
    }

    public List<RequirementUsage> getRequirements(EObject eObject) {
        var allRequirementUsage = this.getAllReachableInResource(eObject, SysmlPackage.eINSTANCE.getRequirementUsage());
        var perspectivePackage = Optional.of(eObject)
                .filter(Element.class::isInstance)
                .map(Element.class::cast)
                .flatMap(this::getArcadiaPerspectivePackage);
        return allRequirementUsage.stream()
                .filter(RequirementUsage.class::isInstance)
                .map(RequirementUsage.class::cast)
                .filter(requirement -> perspectivePackage.equals(this.getArcadiaPerspectivePackage(requirement)))
                .toList();
    }

    public List<AllocationUsage> getDescribes(EObject eObject) {
        var allAllocationUsage = this.getAllReachableInResource(eObject, SysmlPackage.eINSTANCE.getAllocationUsage());
        return allAllocationUsage.stream()
                .filter(AllocationUsage.class::isInstance)
                .map(AllocationUsage.class::cast)
                .filter(allocationUsage -> this.isRequirement(this.getDescribesSource(allocationUsage)))
                .toList();
    }

    public Element getDescribesSource(AllocationUsage describes) {
        return new ModelQueryAQLService().getSourceAllocateEdge(describes);
    }

    public Element getDescribesTarget(AllocationUsage describes) {
        return new ModelQueryAQLService().getTargetAllocateEdge(describes);
    }

    public List<PartUsage> getComponents(EObject eObject) {
        return this.typeQueryService.getElements(eObject, SysmlPackage.eINSTANCE.getPartUsage(), ARCADIA_PREFIX + ARCADIA_COMPONENT).stream()
                .map(PartUsage.class::cast)
                .toList();
    }

    public List<PartUsage> getSubComponents(Element parent) {
        List<PartUsage> result = List.of();
        if (parent instanceof Package packageParent) {
            result = packageParent.getMember().stream()
                    .filter(this::isComponent)
                    .map(PartUsage.class::cast)
                    .toList();
        } else if (this.isComponent(parent)) {
            result = ((PartUsage) parent).getMember().stream()
                    .filter(this::isComponent)
                    .map(PartUsage.class::cast)
                    .toList();
        }
        return result;
    }

    public List<PartUsage> getSubActors(Element parent) {
        return this.getSubComponents(parent).stream()
                .filter(this::isComponentActor)
                .toList();
    }

    public Optional<PartUsage> getParentComponent(EObject element) {
        Optional<PartUsage> parent = Optional.empty();
        if (element instanceof PartUsage component && component.getOwningUsage() instanceof PartUsage parentComponent
                && this.isComponent(parentComponent)) {
            parent = Optional.of(parentComponent);
        } else if (element instanceof PartUsage component && component.getOwner() instanceof PartUsage parentComponent
                && this.isComponent(parentComponent)) {
            parent = Optional.of(parentComponent);
        }
        return parent;
    }

    /**
     * Retrieve the component that allocates the given function, if any.
     *
     * @param function
     *         the {@link ActionUsage} to check.
     * @return an {@link Optional} containing the allocating {@link PartUsage}, or empty if none.
     */
    public Optional<PartUsage> getAllocatingComponent(ActionUsage function) {
        return this.getComponents(function)
                .stream()
                .filter(component -> this.getAllocatedFunctions(component).contains(function))
                .findFirst();
    }

    public List<ActionUsage> getAllocatedFunctions(PartUsage partUsage) {
        return this.getPerformedActions(partUsage, this.isTypedWith(ARCADIA_PREFIX + ARCADIA_FUNCTION));
    }

    public List<ActionUsage> getPerformedActions(Usage usage, Predicate<? super ActionUsage> predicate) {
        return usage.getNestedUsage().stream()
                .filter(PerformActionUsage.class::isInstance)
                .map(PerformActionUsage.class::cast)
                .map(this::getPerformedAction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(predicate)
                .toList();
    }

    public Optional<ActionUsage> getPerformedAction(PerformActionUsage performActionUsage) {
        Optional<ActionUsage> actionUsage = Optional.empty();
        var performedAction = performActionUsage.getPerformedAction();
        if (performActionUsage.equals(performedAction)) {
            ReferenceSubsetting referenceSubSetting = performActionUsage.getOwnedReferenceSubsetting();
            if (referenceSubSetting != null && referenceSubSetting.getReferencedFeature() != null) {
                var feature = referenceSubSetting.getReferencedFeature();
                if (!feature.getOwnedFeatureChaining().isEmpty()) {
                    EList<FeatureChaining> ownedFeatureChaining = feature.getOwnedFeatureChaining();
                    FeatureChaining lastFeatureChaining = ownedFeatureChaining.get(Math.max(0, ownedFeatureChaining.size() - 1));
                    Feature chainingFeature = lastFeatureChaining.getChainingFeature();
                    if (chainingFeature instanceof ActionUsage) {
                        actionUsage = Optional.of((ActionUsage) chainingFeature);
                    }
                }
            }
        } else {
            actionUsage = Optional.of(performedAction);
        }
        return actionUsage;
    }

    public boolean isInFeature(Feature feature) {
        return FeatureDirectionKind.IN.equals(feature.getDirection());
    }

    public boolean isOutFeature(Feature feature) {
        return FeatureDirectionKind.OUT.equals(feature.getDirection());
    }

    public boolean isInOutFeature(Feature feature) {
        return FeatureDirectionKind.INOUT.equals(feature.getDirection());
    }

    public boolean isDescribes(Object eObject) {
        return eObject instanceof AllocationUsage allocationUsage && this.isRequirement(this.getDescribesSource(allocationUsage));
    }

    public boolean canCreateFunctionalExchange(Feature source, Feature target) {
        var sourceFunction = EMFUtils.getFirstAncestor(ActionUsage.class, source, this::isFunction);
        var targetFunction = EMFUtils.getFirstAncestor(ActionUsage.class, target, this::isFunction);

        boolean valid = false;
        if (sourceFunction.isPresent() && targetFunction.isPresent()) {
            boolean validSource = !this.isFunctionPort(source) || this.isOutFeature(source);
            boolean validTarget = !this.isFunctionPort(target) || this.isInFeature(target);
            boolean validHierarchy = !EcoreUtil.isAncestor(sourceFunction.get(), targetFunction.get())
                    && !EcoreUtil.isAncestor(targetFunction.get(), sourceFunction.get());

            valid = validSource && validTarget && validHierarchy;
        }
        return valid;
    }

    public boolean canCreateComponentExchange(Feature source, Feature target) {
        var sourceComponent = EMFUtils.getFirstAncestor(PartUsage.class, source, this::isComponent);
        var targetComponent = EMFUtils.getFirstAncestor(PartUsage.class, target, this::isComponent);
        boolean validComponents = sourceComponent.isPresent() && targetComponent.isPresent();
        // source is valid if not a port (e.g., a component), or not "IN".
        boolean validSource = !this.isComponentPort(source) || !this.isInFeature(source);
        // target is valid if not a port (e.g., a component), or not "OUT".
        boolean validTarget = !this.isComponentPort(target) || !this.isOutFeature(target);
        return validComponents && validSource && validTarget;
    }

    public boolean canCreateCapabilityInvolvement(EObject source, EObject target) {
        return (this.isMission(source) || this.isCapability(source))
                && this.isComponent(target)
                && !this.getInvolvedComponents((Usage) source).contains(target);
    }

    public Optional<Package> getStructurePackage(Element element) {
        return this.getArcadiaPerspectiveOwnedPackage(element, STRUCTURE_PACKAGE);
    }

    public Optional<PartUsage> getRootSystem(Package structurePackage) {
        return structurePackage.getOwnedElement().stream()
                .filter(this::isComponent)
                .map(PartUsage.class::cast)
                .findFirst();
    }

    public boolean isRootSystem(EObject element) {
        return element instanceof PartUsage part
                && part.getOwner() instanceof Package pkg
                && this.isStructurePackage(pkg)
                && this.getRootSystem(pkg).filter(system -> system == part).isPresent();
    }

    public Optional<Package> getFunctionsPackage(Element element) {
        return this.getArcadiaPerspectiveOwnedPackage(element, FUNCTIONS_PACKAGE);
    }

    public Optional<Package> getInterfacesPackage(Element element) {
        return this.getArcadiaPerspectiveOwnedPackage(element, INTERFACES_PACKAGE);
    }

    public Optional<ActionUsage> getRootFunction(Package functionsPackage) {
        return functionsPackage.getOwnedElement().stream()
                .filter(this::isFunction)
                .map(ActionUsage.class::cast)
                .findFirst();
    }

    public Optional<Package> getRequirementsPackage(Element element) {
        return this.getArcadiaPerspectiveOwnedPackage(element, REQUIREMENTS_PACKAGE);
    }

    public Optional<Package> getCapabilitiesPackage(Element element) {
        return this.getArcadiaPerspectiveOwnedPackage(element, CAPABILITIES_PACKAGE);
    }

    public List<OccurrenceUsage> getCapabilities(EObject context) {
        return this.typeQueryService.getElements(context, SysmlPackage.eINSTANCE.getOccurrenceUsage(), ARCADIA_PREFIX + ARCADIA_CAPABILITY).stream()
            .map(OccurrenceUsage.class::cast)
            .toList();
    }

    /**
     * Returns the package named {@code packageName} and owned by the provided {@code element}'s perspective package.
     *
     * @param element
     *         the element in the perspective
     * @param packageName
     *         the name of the perspective owned package to retrieve
     * @return an optional containing the package if it exists, or {@link Optional#empty()} otherwise
     */
    private Optional<Package> getArcadiaPerspectiveOwnedPackage(Element element, String packageName) {
        return this.getArcadiaPerspectivePackage(element)
                .map(Package::getOwnedMember)
                .orElse(new BasicEList<>())
                .stream()
                .filter(Package.class::isInstance)
                .map(Package.class::cast)
                .filter(ownedPackage -> Objects.equals(ownedPackage.getDeclaredName(), packageName))
                .findFirst();
    }

    public List<ItemUsage> getExchangeItems(EObject eObject) {
        return this.typeQueryService.getElements(eObject, SysmlPackage.eINSTANCE.getItemUsage(), ARCADIA_PREFIX + ARCADIA_EXCHANGE_ITEM).stream()
                .map(ItemUsage.class::cast)
                .toList();
    }

    public List<OccurrenceUsage> getMissions(EObject context) {
        return this.typeQueryService.getElements(context, SysmlPackage.eINSTANCE.getOccurrenceUsage(), ARCADIA_PREFIX + ARCADIA_MISSION).stream()
                .map(OccurrenceUsage.class::cast)
                .toList();
    }

    public List<Feature> getExchangePorts(Usage exchange) {
        return exchange.getOwnedRelationship().stream()
                .filter(EndFeatureMembership.class::isInstance)
                .map(EndFeatureMembership.class::cast)
                .flatMap(efm -> efm.getOwnedRelatedElement().stream())
                .filter(FlowEnd.class::isInstance)
                .map(FlowEnd.class::cast)
                .flatMap(flowEnd -> flowEnd.getOwnedRelationship().stream())
                .filter(EndFeatureMembership.class::isInstance)
                .map(EndFeatureMembership.class::cast)
                .flatMap(efm -> efm.getOwnedRelatedElement().stream())
                .filter(ReferenceUsage.class::isInstance)
                .map(ReferenceUsage.class::cast)
                .flatMap(referenceUsage -> referenceUsage.getOwnedRelationship().stream())
                .filter(Redefinition.class::isInstance)
                .map(Redefinition.class::cast)
                .map(Redefinition::getRedefinedFeature)
                .toList();
    }

    /**
     * Finds the closest common ancestor of {@code element1} and {@code element2} which matches {@code predicate}.
     *
     * @param element1
     *         the first element
     * @param element2
     *         the second element
     * @param predicate
     *         the predicate the common ancestor should match
     * @return the common ancestor if it exists
     */
    public Optional<Namespace> findClosestCommonAncestor(Element element1, Element element2, Predicate<EObject> predicate) {
        return this.findClosestCommonAncestor(List.of(element1, element2), predicate);
    }

    /**
     * Finds the closest common ancestor of {@code elements} wich matches {@code predicate}.
     *
     * @param elements
     *         the elements to find the common ancestor of
     * @param predicate
     *         the predicate the common ancestor should match
     * @return the common ancestor if it exists
     */
    public Optional<Namespace> findClosestCommonAncestor(List<Element> elements, Predicate<EObject> predicate) {
        return elements.stream()
                .map(element -> EMFUtils.getAncestors(Namespace.class, element, predicate))
                .reduce((common, ancestors) -> common.stream().filter(ancestors::contains).toList())
                .flatMap(ancestors -> ancestors.stream().findFirst());
    }

    public List<PartUsage> getInvolvedComponents(Usage capability) {
        return this.getFeatureReferenceValue(capability, ARCADIA_INVOLVED_COMPONENTS).stream()
                .filter(this::isComponent)
                .map(PartUsage.class::cast)
                .toList();
    }

    public List<Subsetting> getGeneralizations(EObject context) {
        return this.getAllReachableInResource(context, SysmlPackage.eINSTANCE.getSubsetting()).stream()
                .filter(Subsetting.class::isInstance)
                .map(Subsetting.class::cast)
                .toList();
    }

    public List<Feature> getGeneralizationReferenceValue(Feature capability) {
        return capability.getOwnedRelationship().stream()
                .filter(relationship -> relationship.eClass() == SysmlPackage.eINSTANCE.getSubsetting())
                .map(Subsetting.class::cast)
                .map(this::getGeneralizationTarget)
                .toList();
    }

    public Feature getGeneralizationSource(Subsetting generalization) {
        return generalization.getSubsettingFeature();
    }

    public Feature getGeneralizationTarget(Subsetting generalization) {
        return generalization.getSubsettedFeature();
    }

    /**
     * Returns the realization candidates from the previous perspective.
     *
     * @param usage
     *         the non-null usage whose realization candidates are requested
     * @return the realization candidates, or an empty list if no eligible previous perspective package exists
     */
    public List<Feature> getRealizableElements(Usage usage) {
        List<Feature> result = List.of();
        var perspective = this.getArcadiaPerspective(usage);
        var packageName = this.typeQueryService.getType(usage).map(this::getRealizablePackageName);
        if (perspective.isPresent() && packageName.isPresent()) {
            var sourcePackage = this.getArcadiaPerspectiveSubPackage(usage, perspective.get(), packageName.get());
            var targetPerspective = this.getPreviousPerspectiveRootElement(usage);
            if (sourcePackage.filter(pack -> EcoreUtil.isAncestor(pack, usage)).isPresent() && targetPerspective.isPresent()) {
                result = targetPerspective.get().getOwnedMember().stream()
                        .filter(Package.class::isInstance)
                        .map(Package.class::cast)
                        .filter(pack -> Objects.equals(pack.getDeclaredName(), packageName.get()))
                        .flatMap(pack -> this.getDescendants(pack, this.getRealizedCandidatePredicate(usage)).stream())
                        .map(Feature.class::cast)
                        .toList();
            }
        }
        return result;
    }

    private String getRealizablePackageName(String type) {
        return switch (type) {
            case ARCADIA_PREFIX + ARCADIA_FUNCTION,
                 ARCADIA_PREFIX + ARCADIA_FUNCTIONAL_CHAIN,
                 ARCADIA_PREFIX + ARCADIA_FUNCTIONAL_EXCHANGE,
                 ARCADIA_PREFIX + ARCADIA_EXCHANGE_ITEM,
                 "SysML::ExchangeItem" -> FUNCTIONS_PACKAGE;
            case ARCADIA_PREFIX + ARCADIA_CAPABILITY -> CAPABILITIES_PACKAGE;
            case ARCADIA_PREFIX + ARCADIA_COMPONENT,
                 ARCADIA_PREFIX + ARCADIA_COMPONENT_EXCHANGE,
                 ARCADIA_PREFIX + ARCADIA_COMPONENT_PORT -> STRUCTURE_PACKAGE;
            default -> null;
        };
    }

    private Optional<Package> getPreviousPerspectiveRootElement(Element context) {
        return this.getArcadiaPerspective(context).flatMap(perspective -> {
            return perspective.getPreviousPerspective()
                .flatMap(previousPerspective -> this.getArcadiaPerspectivePackage(context, previousPerspective));
        });
    }

    private Predicate<EObject> getRealizedCandidatePredicate(Usage source) {
        boolean sourceIsActor = this.isComponentActor(source);
        boolean sourceIsFunctionPort = this.isFunctionPort(source);
        boolean sourceIsPort = sourceIsFunctionPort || this.isComponentPort(source);
        var sourceType = this.typeQueryService.getType(source).orElse(null);
        Predicate<EObject> candidatePredicate = eObject -> eObject instanceof Feature feature
                && this.isTypedWith(sourceType).test(feature)
                && sourceIsActor == this.isComponentActor(feature);
        return candidatePredicate
                .and(eObject -> !sourceIsFunctionPort || this.isFunctionPort(eObject))
                .and(eObject -> !sourceIsPort || this.arePortDirectionsCompatible(source, (Feature) eObject));
    }

    private boolean arePortDirectionsCompatible(Feature source, Feature candidate) {
        var sourceDirection = source.getDirection();
        var candidateDirection = candidate.getDirection();
        boolean unspecifiedDirection = sourceDirection == null || candidateDirection == null;
        boolean bidirectional = sourceDirection == FeatureDirectionKind.INOUT || candidateDirection == FeatureDirectionKind.INOUT;
        return unspecifiedDirection || bidirectional || sourceDirection == candidateDirection;
    }

    public List<AllocationUsage> getRealizations(Usage usage) {
        return usage.getOwnedElement().stream()
                .filter(AllocationUsage.class::isInstance)
                .map(AllocationUsage.class::cast)
                .filter(allocation -> this.checkType(allocation, ARCADIA_PREFIX + ARCADIA_REALIZATION))
                .filter(allocation -> Objects.equals(this.modelQueryAQLService.getTargetAllocateEdge(allocation), usage))
                .toList();
    }

    public List<Feature> getRealized(Usage usage) {
        return this.getRealizations(usage).stream()
                .map(this.modelQueryAQLService::getSourceAllocateEdge)
                .filter(Feature.class::isInstance)
                .map(Feature.class::cast)
                .distinct()
                .toList();
    }

    public List<Feature> getRealizing(Usage usage) {
        return this.utilService.getAllReachable(usage, SysmlPackage.eINSTANCE.getAllocationUsage()).stream()
                .filter(AllocationUsage.class::isInstance)
                .map(AllocationUsage.class::cast)
                .filter(allocation -> this.checkType(allocation, ARCADIA_PREFIX + ARCADIA_REALIZATION))
                .filter(allocation -> Objects.equals(this.modelQueryAQLService.getSourceAllocateEdge(allocation), usage))
                .map(this.modelQueryAQLService::getTargetAllocateEdge)
                .filter(Feature.class::isInstance)
                .map(Feature.class::cast)
                .distinct()
                .toList();
    }

    /**
     * Returns the exchange items bound to a function port from its perspective's Interfaces package.
     *
     * @param functionPort
     *         the input or output function port
     * @return the linked exchange items, or an empty list when no binding exists
     */
    public List<ItemUsage> getFunctionPortExchangeItems(Usage functionPort) {
        if (!this.isFunctionPort(functionPort)) {
            return List.of();
        }
        return this.getInterfacesPackage(functionPort).stream()
                .flatMap(pack -> functionPort.getOwnedRelationship().stream()
                        .filter(FeatureValue.class::isInstance)
                        .map(FeatureValue.class::cast)
                        .flatMap(value -> this.extractAllFeatures(value.getValue()).stream())
                        .filter(ItemUsage.class::isInstance)
                        .map(ItemUsage.class::cast)
                        .filter(this::isExchangeItem)
                        .filter(exchangeItem -> EcoreUtil.isAncestor(pack, exchangeItem)))
                .distinct()
                .toList();
    }

    /**
     * An ItemUsage can be linked to a function port if they share the same perspective, it is typed as an exchange item
     * and is under the interface package.
     *
     * @param functionPort
     *            the function port
     * @param exchangeItems
     *            a list of features
     * @return true if all the elements of exchangeItems are interfaces
     */
    public boolean areInterfacesExchangeItems(Usage functionPort, List<Feature> exchangeItems) {
        return !exchangeItems.isEmpty() &&
                this.getInterfacesPackage(functionPort)
                        .filter(pack -> exchangeItems.stream().allMatch(exchangeItem -> this.isExchangeItem(exchangeItem)
                                && EcoreUtil.isAncestor(pack, exchangeItem)))
                        .isPresent();
    }

    /**
     * Check if an involvement can be created between two functional chains
     *
     * @param functionalChain
     *            The owner of the involvement
     * @param referencedFunctionalChain
     *            The element involved in the functional chain
     * @return true if both endpoints are functional chains and if no indirect self-references are created.
     */
    public boolean canCreateFunctionalChainInvolvement(ActionUsage functionalChain, ActionUsage referencedFunctionalChain) {
        return this.isFunctionalChain(functionalChain) && this.isFunctionalChain(referencedFunctionalChain)
                && !this.wouldCreateFunctionalChainCycle(functionalChain, referencedFunctionalChain);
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
                pending.addAll(this.getPerformedActions(chain, this::isFunctionalChain));
            }
        }
        return false;
    }

    /**
     * Check whether an exchange context can be added to a functional chain.
     *
     * @param involvementLink
     *            The functional chain involvement link being contextualized
     * @param name
     *            The name of the context
     * @param expression
     *            The functional chain involvement link being contextualized
     * @return true if the involvementLink is owned by a functional chain and if the name and expression are not null
     */
    public boolean canCreateFunctionalChainExchangeContext(FlowUsage involvementLink, String name, Expression expression) {
        return involvementLink != null && this.isFunctionalChain(involvementLink.getOwner()) && expression != null;
    }

    /**
     * Check if a binding can be created between two involvements of the same function in the supplied functional chain.
     * <p>
     * Each chain reference must belong to the supplied owner and reference the corresponding involvement's chain. A
     * reference may be {@code null} only for an involvement directly owned by the supplied chain.
     *
     * @param owningFunctionalChain
     *            The chain that would own the binding.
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
    public boolean canCreateFunctionalChainBinding(ActionUsage owningFunctionalChain, PerformActionUsage sourceInvolvement, PerformActionUsage targetInvolvement,
            PerformActionUsage sourceChainReference, PerformActionUsage targetChainReference) {
        if (sourceInvolvement != null && targetInvolvement != null && this.isFunctionalChain(owningFunctionalChain)) {
            var optFunction = this.getPerformedAction(sourceInvolvement)
                    .filter(this::isFunction);

            return optFunction.isPresent() && optFunction.equals(this.getPerformedAction(targetInvolvement))
                    && this.isFunctionalChainBindingReference(owningFunctionalChain, sourceInvolvement.getOwner(), sourceChainReference)
                    && this.isFunctionalChainBindingReference(owningFunctionalChain, targetInvolvement.getOwner(), targetChainReference);
        }
        return false;
    }

    private boolean isFunctionalChainBindingReference(ActionUsage owningFunctionalChain, Element involvedChain, PerformActionUsage chainReference) {
        if (chainReference == null) {
            return involvedChain == owningFunctionalChain;
        }
        return this.isFunctionalChain(involvedChain) && chainReference.getOwner() == owningFunctionalChain
                && this.getPerformedAction(chainReference).orElse(null) == involvedChain;
    }
}
