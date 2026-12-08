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

import static org.assertj.core.api.Assertions.assertThat;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_ALLOCATED_EXCHANGE_ITEMS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_ALLOCATED_FUNCTIONAL_EXCHANGES;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_ALLOCATED_FUNCTIONS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_ALLOCATED_FUNCTION_PORTS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_EXCHANGED_ITEMS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_INVOLVED_FUNCTIONAL_EXCHANGES;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_INVOLVED_FUNCTIONS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_REALIZED;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_REALIZING;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_SOURCE;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_TARGET;

import java.util.List;

import org.eclipse.capella.tests.semantic.AbstractSemanticTests;
import org.eclipse.syson.sysml.FeatureDirectionKind;
import org.eclipse.syson.sysml.SysmlFactory;
import org.junit.jupiter.api.Test;

/**
 * Tests perspective-specific and owner-specific Arcadia reference labels.
 *
 * @author gdaniel
 */
public class ArcadiaReferenceLabelServiceTests extends AbstractSemanticTests {

    private final ArcadiaReferenceLabelService service = new ArcadiaReferenceLabelService();

    private final CommonCreationService creationService = new CommonCreationService();

    @Test
    public void getReferenceLabelShouldReturnNominalLabels() {
        var perspective = this.capellaModel.getLogicalArchitecturePerspective();
        var function = perspective.getFunctionsPackage().getRootFunction().getElement();
        var sourceFunction = this.creationService.createFunction(function);
        var targetFunction = this.creationService.createFunction(function);
        var functionalExchange = this.creationService.createFunctionalExchange(sourceFunction, targetFunction);
        var chain = this.creationService.createFunctionalChain(function, List.of());
        var structure = perspective.getStructurePackage().getElement();
        var sourceComponent = this.creationService.createComponent(structure);
        var targetComponent = this.creationService.createComponent(structure);
        var componentExchange = this.creationService.createComponentExchange(sourceComponent, targetComponent);
        var port = this.creationService.createComponentPort(sourceComponent, FeatureDirectionKind.IN);

        assertThat(this.service.getReferenceLabel(chain, ARCADIA_INVOLVED_FUNCTIONAL_EXCHANGES)).isEqualTo("Involved Functional Exchanges");
        assertThat(this.service.getReferenceLabel(chain, ARCADIA_INVOLVED_FUNCTIONS)).isEqualTo("Involved Functions");
        assertThat(this.service.getReferenceLabel(functionalExchange, ARCADIA_SOURCE)).isEqualTo("Source Function");
        assertThat(this.service.getReferenceLabel(functionalExchange, ARCADIA_TARGET)).isEqualTo("Target Function");
        assertThat(this.service.getReferenceLabel(componentExchange, ARCADIA_SOURCE)).isEqualTo("Source Port");
        assertThat(this.service.getReferenceLabel(componentExchange, ARCADIA_TARGET)).isEqualTo("Target Port");
        assertThat(this.service.getReferenceLabel(sourceComponent, ARCADIA_ALLOCATED_FUNCTIONS)).isEqualTo("Allocated Functions");
        assertThat(this.service.getReferenceLabel(port, ARCADIA_ALLOCATED_FUNCTION_PORTS)).isEqualTo("Allocated Function Ports");
        assertThat(this.service.getReferenceLabel(componentExchange, ARCADIA_ALLOCATED_EXCHANGE_ITEMS)).isEqualTo("Allocated Exchange Items");
        assertThat(this.service.getReferenceLabel(componentExchange, ARCADIA_ALLOCATED_FUNCTIONAL_EXCHANGES)).isEqualTo("Allocated Functional Exchanges");
        assertThat(this.service.getReferenceLabel(functionalExchange, ARCADIA_EXCHANGED_ITEMS)).isEqualTo("Exchanged Items");
        assertThat(this.service.getReferenceLabel(function, ARCADIA_REALIZED)).isEqualTo("Realized System Functions");
        assertThat(this.service.getReferenceLabel(function, ARCADIA_REALIZING)).isEqualTo("Realizing Physical Functions");
    }

    @Test
    public void getReferenceLabelWhenOperationalAnalysisShouldReturnOperationalLabels() {
        var perspective = this.capellaModel.getOperationalAnalysisPerspective();
        var activity = perspective.getFunctionsPackage().getRootFunction().getElement();
        var sourceActivity = this.creationService.createFunction(activity);
        var targetActivity = this.creationService.createFunction(activity);
        var interaction = this.creationService.createFunctionalExchange(sourceActivity, targetActivity);
        var process = this.creationService.createFunctionalChain(activity, List.of());
        var structure = perspective.getStructurePackage().getElement();
        var sourceEntity = this.creationService.createComponent(structure);
        var targetEntity = this.creationService.createComponent(structure);
        var communicationMean = this.creationService.createComponentExchange(sourceEntity, targetEntity);

        assertThat(this.service.getReferenceLabel(process, ARCADIA_INVOLVED_FUNCTIONAL_EXCHANGES)).isEqualTo("Involved Interactions");
        assertThat(this.service.getReferenceLabel(process, ARCADIA_INVOLVED_FUNCTIONS)).isEqualTo("Involved Operational Activities");
        assertThat(this.service.getReferenceLabel(interaction, ARCADIA_SOURCE)).isEqualTo("Source Operational Activity");
        assertThat(this.service.getReferenceLabel(interaction, ARCADIA_TARGET)).isEqualTo("Target Operational Activity");
        assertThat(this.service.getReferenceLabel(sourceEntity, ARCADIA_ALLOCATED_FUNCTIONS)).isEqualTo("Allocated Operational Activities");
        assertThat(this.service.getReferenceLabel(communicationMean, ARCADIA_ALLOCATED_FUNCTIONAL_EXCHANGES)).isEqualTo("Allocated Interactions");
        // Source and target ports may be renamed or removed in the future, see #483
        assertThat(this.service.getReferenceLabel(communicationMean, ARCADIA_SOURCE)).isEqualTo("Source Port");
        assertThat(this.service.getReferenceLabel(communicationMean, ARCADIA_TARGET)).isEqualTo("Target Port");
        assertThat(this.service.getReferenceLabel(activity, ARCADIA_REALIZED)).isEmpty();
        assertThat(this.service.getReferenceLabel(activity, ARCADIA_REALIZING)).isEqualTo("Realizing System Functions");
    }

    @Test
    public void getReferenceLabelShouldReturnTraceabilityLabelsAndAvailability() {
        var operationalFunction = this.capellaModel.getOperationalAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var systemFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var logicalFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var physicalFunction = this.capellaModel.getPhysicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var component = this.creationService.createComponent(this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement());
        var systemInput = this.creationService.createFunctionPort(systemFunction, FeatureDirectionKind.IN);
        var systemOutput = this.creationService.createFunctionPort(systemFunction, FeatureDirectionKind.OUT);
        var logicalInput = this.creationService.createFunctionPort(logicalFunction, FeatureDirectionKind.IN);
        var logicalOutput = this.creationService.createFunctionPort(logicalFunction, FeatureDirectionKind.OUT);
        var unsupportedFunction = SysmlFactory.eINSTANCE.createActionUsage();

        assertThat(this.service.getReferenceLabel(operationalFunction, ARCADIA_REALIZED)).isEmpty();
        assertThat(this.service.getReferenceLabel(systemFunction, ARCADIA_REALIZED)).isEqualTo("Realized Operational Activities");
        assertThat(this.service.getReferenceLabel(logicalFunction, ARCADIA_REALIZED)).isEqualTo("Realized System Functions");
        assertThat(this.service.getReferenceLabel(physicalFunction, ARCADIA_REALIZED)).isEqualTo("Realized Logical Functions");

        assertThat(this.service.getReferenceLabel(operationalFunction, ARCADIA_REALIZING)).isEqualTo("Realizing System Functions");
        assertThat(this.service.getReferenceLabel(systemFunction, ARCADIA_REALIZING)).isEqualTo("Realizing Logical Functions");
        assertThat(this.service.getReferenceLabel(logicalFunction, ARCADIA_REALIZING)).isEqualTo("Realizing Physical Functions");
        assertThat(this.service.getReferenceLabel(component, ARCADIA_REALIZING)).isEqualTo("Realizing Configuration Items");

        assertThat(this.service.getReferenceLabel(logicalInput, ARCADIA_REALIZED)).isEqualTo("Realized Function Input Ports");
        assertThat(this.service.getReferenceLabel(logicalOutput, ARCADIA_REALIZED)).isEqualTo("Realized Function Output Ports");
        assertThat(this.service.getReferenceLabel(systemInput, ARCADIA_REALIZING)).isEqualTo("Realizing Function Input Ports");
        assertThat(this.service.getReferenceLabel(systemOutput, ARCADIA_REALIZING)).isEqualTo("Realizing Function Output Ports");
        assertThat(this.service.getReferenceLabel(systemInput, ARCADIA_REALIZED)).isEmpty();
        assertThat(this.service.getReferenceLabel(systemOutput, ARCADIA_REALIZED)).isEmpty();

        assertThat(this.service.getReferenceLabel(unsupportedFunction, ARCADIA_REALIZED)).isEmpty();
        assertThat(this.service.getReferenceLabel(unsupportedFunction, ARCADIA_REALIZING)).isEmpty();
    }
}
