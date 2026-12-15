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
package org.eclipse.capella.application.configuration.explorer.services;

import static org.eclipse.capella.model.transverse.services.ArcadiaEngineeringPerspective.LogicalArchitecture;
import static org.eclipse.capella.model.transverse.services.ArcadiaEngineeringPerspective.OperationalAnalysis;
import static org.eclipse.capella.model.transverse.services.ArcadiaEngineeringPerspective.PhysicalArchitecture;
import static org.eclipse.capella.model.transverse.services.ArcadiaEngineeringPerspective.SystemAnalysis;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_ACTOR;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_CAPABILITY;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_COMPONENT;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_EXCHANGE_ITEM;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_FUNCTION;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_FUNCTIONAL_CHAIN;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_MISSION;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_NODE_COMPONENT;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.CAPABILITIES_PACKAGE;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.DATA_PACKAGE;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.FUNCTION_PACKAGE;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.INTERFACES_PACKAGE;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.PACKAGE;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.REQUIREMENT;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.REQUIREMENTS_PACKAGE;

import java.util.List;

import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.capella.model.transverse.services.AbstractArcadiaSwitch;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.core.api.ChildCreationDescription;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.Package;

/**
 * Defines explorer child creation descriptions for Arcadia concepts and their containing packages.
 *
 * @author tbezierslafosse
 */
public class ArcadiaChildCreationDescriptionSwitch extends AbstractArcadiaSwitch<List<ChildCreationDescription>> {

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final PAQueryService paQueryService = new PAQueryService();

    @Override
    protected List<ChildCreationDescription> caseFunction(Element element) {
        return List.of(this.createFunctionChildCreationDescription(element),
                this.createFunctionPackageChildCreationDescription(element),
                this.createFunctionalChainChildCreationDescription(element));
    }

    @Override
    protected List<ChildCreationDescription> caseCapability(Element element) {
        return List.of(this.createFunctionalChainChildCreationDescription(element));
    }

    @Override
    protected List<ChildCreationDescription> caseComponent(Element element) {
        return switch (element) {
            case Element e when this.commonQueryService.isComponentHumanActor(e) -> List.of();
            case Element e when this.commonQueryService.isInPerspective(e, SystemAnalysis) -> List.of(this.createActorChildCreationDescription(e));
            case Element e when this.commonQueryService.isInPerspective(e, PhysicalArchitecture) && this.commonQueryService.isRootSystem(e) ->
                List.of(this.createNodeComponentChildCreationDescription(e), this.createBehaviorComponent(), this.createActorChildCreationDescription(e));
            case Element e when this.commonQueryService.isInPerspective(e, PhysicalArchitecture) -> this.caseNodeComponent(e);
            case Element e when this.commonQueryService.isInPerspective(e, OperationalAnalysis) || !this.commonQueryService.isComponentActor(e) ->
                List.of(this.createComponentChildCreationDescription(e), this.createActorChildCreationDescription(e));
            default -> List.of(this.createActorChildCreationDescription(element));
        };
    }

    @Override
    protected List<ChildCreationDescription> caseNodeComponent(Element element) {
        return switch (element) {
            case Element e when this.paQueryService.canCreatePhysicalNodeComponent(e) -> List.of(this.createNodeComponentChildCreationDescription(e), this.createActorChildCreationDescription(e));
            default -> List.of();
        };
    }

    @Override
    protected List<ChildCreationDescription> caseBehaviorComponent(Element element) {
        if (this.paQueryService.canCreatePhysicalBehaviorComponent(element)) {
            return List.of(this.createBehaviorComponent());
        }
        return List.of();
    }

    @Override
    protected List<ChildCreationDescription> defaultCase(Element element) {
        return switch (element) {
            case Package pkg -> this.createPackageChildCreationDescriptions(pkg);
            case null, default -> List.of();
        };
    }

    private List<ChildCreationDescription> createPackageChildCreationDescriptions(Package element) {
        // Common package roles take precedence, including for packages nested under Structure.
        return switch (element) {
            case Package pkg when this.commonQueryService.isFunctionsPackage(pkg) && this.commonQueryService.getRootFunction(pkg).isPresent() -> List.of();
            case Package pkg when this.commonQueryService.isFunctionsPackage(pkg) -> List.of(this.createFunctionChildCreationDescription(pkg));
            case Package pkg when this.commonQueryService.isFunctionSubPackage(pkg) -> this.caseFunction(pkg);
            case Package pkg when this.commonQueryService.isRequirementsPackage(pkg) || this.commonQueryService.isRequirementsSubPackage(pkg) ->
                List.of(this.createChildCreationDescription(REQUIREMENT, REQUIREMENT, REQUIREMENT),
                    this.createPackageChildCreationDescription(REQUIREMENTS_PACKAGE));
            case Package pkg when this.commonQueryService.isDataPackage(pkg) || this.commonQueryService.isDataSubPackage(pkg) ->
                List.of(this.createChildCreationDescription(ARCADIA_EXCHANGE_ITEM, ARCADIA_EXCHANGE_ITEM, ARCADIA_EXCHANGE_ITEM),
                    this.createPackageChildCreationDescription(DATA_PACKAGE));
            case Package pkg when this.commonQueryService.isInterfacesPackage(pkg) || this.commonQueryService.isInterfacesSubPackage(pkg) ->
                List.of(this.createChildCreationDescription(ARCADIA_EXCHANGE_ITEM, ARCADIA_EXCHANGE_ITEM, ARCADIA_EXCHANGE_ITEM),
                    this.createPackageChildCreationDescription(INTERFACES_PACKAGE));
            default -> this.createPerspectivePackageChildCreationDescriptions(element);
        };
    }

    private List<ChildCreationDescription> createPerspectivePackageChildCreationDescriptions(Package pkg) {
        var perspective = this.commonQueryService.getArcadiaPerspective(pkg).orElse(null);
        List<ChildCreationDescription> descriptions = List.of();
        if (this.commonQueryService.isCapabilitiesPackage(pkg) || this.commonQueryService.isCapabilitiesSubPackage(pkg)) {
            if (perspective == SystemAnalysis) {
                descriptions = List.of(this.createCapabilityChildCreationDescription(pkg), this.createChildCreationDescription(ARCADIA_MISSION, ARCADIA_MISSION, ARCADIA_MISSION),
                        this.createPackageChildCreationDescription(CAPABILITIES_PACKAGE));
            } else {
                descriptions = List.of(this.createCapabilityChildCreationDescription(pkg), this.createPackageChildCreationDescription(CAPABILITIES_PACKAGE));
            }
        } else if (this.commonQueryService.isStructurePackage(pkg)) {
            descriptions = this.createStructurePackageChildCreationDescriptions(pkg);
        } else if (this.commonQueryService.isStructureSubPackage(pkg)) {
            descriptions = this.createStructureSubPackageChildCreationDescriptions(pkg);
        }
        return descriptions;
    }

    private List<ChildCreationDescription> createStructurePackageChildCreationDescriptions(Package pkg) {
        return switch (this.commonQueryService.getArcadiaPerspective(pkg).orElse(null)) {
            case OperationalAnalysis, LogicalArchitecture ->
                List.of(this.createComponentChildCreationDescription(pkg), this.createActorChildCreationDescription(pkg), this.createStructurePackageChildCreationDescription(pkg));
            case SystemAnalysis -> List.of(this.createActorChildCreationDescription(pkg), this.createStructurePackageChildCreationDescription(pkg));
            case PhysicalArchitecture -> List.of(this.createActorChildCreationDescription(pkg), this.createStructurePackageChildCreationDescription(pkg));
            case null, default -> List.of();
        };
    }

    private List<ChildCreationDescription> createStructureSubPackageChildCreationDescriptions(Package pkg) {
        return switch (this.commonQueryService.getArcadiaPerspective(pkg).orElse(null)) {
            case OperationalAnalysis, LogicalArchitecture ->
                List.of(this.createComponentChildCreationDescription(pkg), this.createActorChildCreationDescription(pkg), this.createStructurePackageChildCreationDescription(pkg));
            case SystemAnalysis -> List.of(this.createStructurePackageChildCreationDescription(pkg));
            case PhysicalArchitecture -> List.of(this.createActorChildCreationDescription(pkg), this.createStructurePackageChildCreationDescription(pkg));
            case null, default -> List.of();
        };
    }

    private ChildCreationDescription createFunctionChildCreationDescription(Element element) {
        return switch (this.commonQueryService.getArcadiaPerspective(element).orElse(null)) {
            case OperationalAnalysis -> this.createChildCreationDescription(ARCADIA_FUNCTION, "Operational Activity", "OperationalActivity");
            case SystemAnalysis -> this.createChildCreationDescription(ARCADIA_FUNCTION, ARCADIA_FUNCTION, "SystemFunction");
            case LogicalArchitecture -> this.createChildCreationDescription(ARCADIA_FUNCTION, ARCADIA_FUNCTION, "LogicalFunction");
            case PhysicalArchitecture -> this.createChildCreationDescription(ARCADIA_FUNCTION, ARCADIA_FUNCTION, "PhysicalFunction");
            case null, default -> this.createChildCreationDescription(ARCADIA_FUNCTION, ARCADIA_FUNCTION, ARCADIA_FUNCTION);
        };
    }

    private ChildCreationDescription createFunctionPackageChildCreationDescription(Element element) {
        return this.commonQueryService.getArcadiaPerspective(element)
                .filter(OperationalAnalysis::equals)
                .map(any -> this.createChildCreationDescription(FUNCTION_PACKAGE, "Operational Activity Package", "LogicalFunctionPkg"))
                .orElseGet(() -> this.createChildCreationDescription(FUNCTION_PACKAGE, "Function Package", "LogicalFunctionPkg"));
    }

    private ChildCreationDescription createFunctionalChainChildCreationDescription(Element element) {
        return this.commonQueryService.getArcadiaPerspective(element)
                .filter(OperationalAnalysis::equals)
                .map(any -> this.createChildCreationDescription(ARCADIA_FUNCTIONAL_CHAIN, "Operational Process", "OperationalProcess"))
                .orElseGet(() -> this.createChildCreationDescription(ARCADIA_FUNCTIONAL_CHAIN, ARCADIA_FUNCTIONAL_CHAIN, ARCADIA_FUNCTIONAL_CHAIN));
    }

    private ChildCreationDescription createComponentChildCreationDescription(Element element) {
        return switch (this.commonQueryService.getArcadiaPerspective(element).orElse(null)) {
            case OperationalAnalysis -> this.createChildCreationDescription(ARCADIA_COMPONENT, "Operational Entity", "OperationalEntity");
            case LogicalArchitecture -> this.createChildCreationDescription(ARCADIA_COMPONENT, ARCADIA_COMPONENT, "LogicalComponent");
            case PhysicalArchitecture -> this.createChildCreationDescription(ARCADIA_COMPONENT, ARCADIA_COMPONENT, "PhysicalComponent");
            case null, default -> this.createChildCreationDescription(ARCADIA_COMPONENT, ARCADIA_COMPONENT, ARCADIA_COMPONENT);
        };
    }

    private ChildCreationDescription createBehaviorComponent() {
        return this.createChildCreationDescription(CommonQueryService.ARCADIA_BEHAVIOR_COMPONENT, "Behavior Physical Component", "BehaviorComponent");
    }

    private ChildCreationDescription createNodeComponentChildCreationDescription(Element element) {
        return switch (this.commonQueryService.getArcadiaPerspective(element).orElse(null)) {
            case PhysicalArchitecture -> this.createChildCreationDescription(ARCADIA_NODE_COMPONENT, "Node Physical Component", "PhysicalNodeComponent");
            case null, default -> this.createChildCreationDescription(ARCADIA_NODE_COMPONENT, ARCADIA_NODE_COMPONENT, ARCADIA_NODE_COMPONENT);
        };
    }

    private ChildCreationDescription createActorChildCreationDescription(Element element) {
        return switch (this.commonQueryService.getArcadiaPerspective(element).orElse(null)) {
            case OperationalAnalysis -> this.createChildCreationDescription(ARCADIA_ACTOR, "Human Actor", "ActorHuman");
            case SystemAnalysis -> this.createChildCreationDescription(ARCADIA_ACTOR, ARCADIA_ACTOR, "SystemActor");
            case LogicalArchitecture -> this.createChildCreationDescription(ARCADIA_ACTOR, ARCADIA_ACTOR, "LogicalActor");
            case PhysicalArchitecture -> this.createChildCreationDescription(ARCADIA_ACTOR, "Physical Actor", "PhysicalActor");
            case null, default -> this.createChildCreationDescription(ARCADIA_ACTOR, ARCADIA_ACTOR, "Actor");
        };
    }

    private ChildCreationDescription createCapabilityChildCreationDescription(Element element) {
        return this.commonQueryService.getArcadiaPerspective(element)
                .filter(OperationalAnalysis::equals)
                .map(any -> this.createChildCreationDescription(ARCADIA_CAPABILITY, "Operational Capability", "OperationalCapability"))
                .orElseGet(() -> this.createChildCreationDescription(ARCADIA_CAPABILITY, ARCADIA_CAPABILITY, ARCADIA_CAPABILITY));
    }

    private ChildCreationDescription createStructurePackageChildCreationDescription(Element element) {
        var perspective = this.commonQueryService.getArcadiaPerspective(element).orElse(null);
        String label = switch (perspective) {
            case OperationalAnalysis -> "Entity Package";
            case SystemAnalysis -> "System Component Package";
            case LogicalArchitecture -> "Logical Component Package";
            case PhysicalArchitecture -> "Physical Component Package";
            case null, default -> "Component Package";
        };
        return this.createChildCreationDescription(PACKAGE, label, "LogicalComponentPkg");
    }

    private ChildCreationDescription createPackageChildCreationDescription(String packageName) {
        return this.createChildCreationDescription(PACKAGE, packageName + " " + PACKAGE, packageName + "Pkg");
    }

    private ChildCreationDescription createChildCreationDescription(String type, String label, String icon) {
        return new ChildCreationDescription(CapellaEditService.ID_PREFIX + type, label, List.of("/icons/full/obj16/" + icon + ".svg"));
    }
}
