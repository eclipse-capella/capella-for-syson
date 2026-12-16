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
package org.eclipse.capella.model.services.logical.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonDeletionService;
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.eclipse.syson.sysml.ActionUsage;
import org.eclipse.syson.sysml.FlowUsage;
import org.eclipse.syson.sysml.Package;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.PerformActionUsage;
import org.eclipse.syson.sysml.ReferenceSubsetting;
import org.eclipse.syson.sysml.SysmlPackage;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link LAMutationService}.
 *
 * @author fbarbin
 */
public class LAMutationServiceTests extends AbstractSemanticTests {

    private final CommonDeletionService commonDeletionService = new CommonDeletionService();

    private final CommonCreationService commonCreationService = new CommonCreationService();

    private final CommonUpdateService commonUpdateService = new CommonUpdateService();

    private final CommonQueryService commonQueryService = new CommonQueryService();

    private final LAMutationService laMutationService = new LAMutationService();

    private final LATestModelFixture fixture = new LATestModelFixture();

    @Test
    public void createComponentFromLABRootShouldAddComponentToSystem() {
        Package structurePackage = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage system = this.getSystem(structurePackage);

        PartUsage createdComponent = this.laMutationService.createComponentLA(structurePackage);

        assertThat(system.getOwnedElement()).contains(createdComponent);
        assertThat(structurePackage.getOwnedElement()).doesNotContain(createdComponent);
    }

    @Test
    public void createComponentInsideExistingComponentShouldAddItToComponent() {
        Package structurePackage = this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement();
        PartUsage system = this.getSystem(structurePackage);
        PartUsage partUsage = this.laMutationService.createComponentLA(system);

        PartUsage createdComponent = this.laMutationService.createComponentLA(partUsage);

        assertThat(partUsage.getOwnedElement()).contains(createdComponent);
        assertThat(structurePackage.getOwnedElement()).doesNotContain(createdComponent);
    }

    @Test
    public void setPerformActionShouldAllocateFunction() {
        Package root = this.fixture.createRootPackage();
        PartUsage component = this.fixture.createArcadiaTypedComponent(root, "Component");
        ActionUsage function = this.fixture.createArcadiaTypedFunction(root, "Function 1");

        this.commonUpdateService.setPerformAction(component, function);

        List<ActionUsage> allocatedFunctions = this.getAllocatedFunctions(component);
        assertThat(allocatedFunctions).containsExactly(function);
    }


    @Test
    public void deletePerformedActionUsageShouldRemoveOnlySelectedAllocation() {
        Package root = this.fixture.createRootPackage();
        PartUsage component = this.fixture.createArcadiaTypedComponent(root, "Component");
        ActionUsage function1 = this.fixture.createArcadiaTypedFunction(root, "Function 1");
        ActionUsage function2 = this.fixture.createArcadiaTypedFunction(root, "Function 2");

        this.commonUpdateService.setPerformAction(component, function1);
        this.commonUpdateService.setPerformAction(component, function2);
        this.commonDeletionService.deletePerformedActionUsage(component, function1);

        List<ActionUsage> allocatedFunctions = this.getAllocatedFunctions(component);
        assertThat(allocatedFunctions).containsExactly(function2);
    }

    @Test
    public void deleteFunctionShouldRemoveItsAllocationAndRetainOtherFunctions() {
        Package root = this.fixture.createRootPackage();
        this.fixture.attachCrossReferenceAdapter(root);

        PartUsage component = this.fixture.createArcadiaTypedComponent(root, "Component");
        ActionUsage functionToDelete = this.fixture.createArcadiaTypedFunction(root, "Function To Delete");
        ActionUsage functionToKeep = this.fixture.createArcadiaTypedFunction(root, "Function To Keep");
        this.commonUpdateService.setPerformAction(component, functionToDelete);
        this.commonUpdateService.setPerformAction(component, functionToKeep);

        this.commonDeletionService.delete(functionToDelete);

        assertThat(root.getOwnedElement()).doesNotContain(functionToDelete);
        assertThat(root.getOwnedElement()).contains(functionToKeep);
        assertThat(this.getAllocatedFunctions(component)).containsExactly(functionToKeep);
    }

    @Test
    public void updatePayloadShouldReplaceExistingPayload() {
        var perspective = this.capellaModel.getLogicalArchitecturePerspective();
        var root = perspective.getFunctionsPackage().getRootFunction().getElement();
        var source = this.commonCreationService.createFunction(root);
        var target = this.commonCreationService.createFunction(root);
        var functionalExchange = this.commonCreationService.createFunctionalExchange(source, target);
        var exchangeItem1 = this.commonCreationService.createNewExchangeItem(perspective.getInterfacesPackage().getElement());
        var exchangeItem2 = this.commonCreationService.createNewExchangeItem(perspective.getInterfacesPackage().getElement());
        var exchangeItem3 = this.commonCreationService.createNewExchangeItem(perspective.getInterfacesPackage().getElement());
        String payloadQualifiedName = "Arcadia::FunctionalExchange::payload";

        this.commonUpdateService.updatePayload(functionalExchange, payloadQualifiedName, List.of(exchangeItem1));
        var firstPayloadFeature = functionalExchange.getPayloadFeature();
        assertThat(firstPayloadFeature).isNotNull();
        assertThat(firstPayloadFeature.getOwnedRedefinition()).singleElement().satisfies(redefinition ->
                assertThat(redefinition.getRedefinedFeature().getQualifiedName()).isEqualTo(payloadQualifiedName));
        assertThat(firstPayloadFeature.getOwnedTyping()).isEmpty();
        assertThat(this.commonQueryService.getFunctionalExchangePayload(functionalExchange)).containsExactly(exchangeItem1);

        this.commonUpdateService.updatePayload(functionalExchange, payloadQualifiedName, List.of(exchangeItem2, exchangeItem3));

        assertThat(functionalExchange.getPayloadFeature()).isNotNull();
        assertThat(functionalExchange.getPayloadFeature()).isNotSameAs(firstPayloadFeature);
        assertThat(firstPayloadFeature.eResource()).isNull();
        assertThat(this.commonQueryService.getFunctionalExchangePayload(functionalExchange)).containsExactly(exchangeItem2, exchangeItem3);
    }

    @Test
    public void setArcadiaReferenceFeatureShouldReplaceReferenceValues() {
        Package root = this.fixture.createRootPackage();
        ActionUsage functionalChain = this.fixture.createArcadiaTypedFunctionalChain(root, "Functional Chain");

        String referencePrefix = "Arcadia::FunctionalChain";
        String referenceName = "involvedFunctionalExchanges";
        this.fixture.createLibraryReference(root, "FunctionalChain", referenceName);

        FlowUsage functionalExchange1 = this.fixture.createFlowUsage(root, "Functional Exchange 1");
        FlowUsage functionalExchange2 = this.fixture.createFlowUsage(root, "Functional Exchange 2");
        FlowUsage functionalExchange3 = this.fixture.createFlowUsage(root, "Functional Exchange 3");

        CommonQueryService commonQueryService = new CommonQueryService();

        this.commonUpdateService.setArcadiaReferenceFeature(functionalChain, referencePrefix, referenceName, functionalExchange1, SysmlPackage.eINSTANCE.getReferenceUsage().getName());
        assertThat(commonQueryService.getFeatureReferenceValue(functionalChain, referenceName)).containsExactly(functionalExchange1);

        this.commonUpdateService.setArcadiaReferenceFeature(functionalChain, referencePrefix, referenceName, List.of(functionalExchange2, functionalExchange3),
                SysmlPackage.eINSTANCE.getReferenceUsage().getName());
        assertThat(commonQueryService.getFeatureReferenceValue(functionalChain, referenceName)).containsExactlyInAnyOrder(functionalExchange2, functionalExchange3);
    }

    private List<ActionUsage> getAllocatedFunctions(PartUsage component) {
        return component.getNestedUsage().stream()
                .filter(PerformActionUsage.class::isInstance)
                .map(PerformActionUsage.class::cast)
                .map(performActionUsage -> performActionUsage.getOwnedRelationship().stream()
                        .filter(ReferenceSubsetting.class::isInstance)
                        .map(ReferenceSubsetting.class::cast)
                        .findFirst()
                        .map(ReferenceSubsetting::getReferencedFeature)
                        .orElse(null))
                .filter(ActionUsage.class::isInstance)
                .map(ActionUsage.class::cast)
                .toList();
    }

    private PartUsage getSystem(Package structurePackage) {
        return structurePackage.getOwnedElement().stream()
                .filter(commonQueryService::isComponent)
                .map(PartUsage.class::cast)
                .findFirst()
                .orElseThrow();
    }
}
