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
package org.eclipse.capella.application.configuration.details.view.semanticbrowser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.util.List;
import java.util.Set;

import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.capella.tests.fixtures.CapellaModel;
import org.eclipse.capella.tests.fixtures.SemanticDataTestFixture;
import org.eclipse.sirius.components.collaborative.api.IRepresentationSearchService;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.sirius.components.core.api.ILabelService;
import org.eclipse.sirius.components.forms.components.TreeComponent;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.web.domain.boundedcontexts.representationdata.services.api.IRepresentationMetadataSearchService;
import org.eclipse.syson.sysml.FeatureDirectionKind;
import org.eclipse.syson.sysml.SysmlFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests categories in the semantic browser.
 *
 * @author Jerome Gout
 */
public class SemanticBrowserServiceTests {

    private static final SemanticDataTestFixture FIXTURE = new SemanticDataTestFixture();

    private static final String INCOMING_FUNCTIONAL_EXCHANGES = "Incoming Functional Exchanges";

    private static final String OUTGOING_FUNCTIONAL_EXCHANGES = "Outgoing Functional Exchanges";

    private static final String IN_FLOW_PORTS = "In Flow Ports";

    private static final String OUT_FLOW_PORTS = "Out Flow Ports";

    private static final String FUNCTIONAL_CHAINS = "Functional Chains";

    private static final String REALIZED = "Realized System Functions";

    private static final String REALIZING = "Realizing Logical Functions";

    private final SemanticBrowserService service = new SemanticBrowserService(
            mock(IRepresentationMetadataSearchService.class), mock(IIdentityService.class), mock(IRepresentationSearchService.class));

    private final CommonUpdateService updateService = new CommonUpdateService();

    private CapellaModel capellaModel;

    @BeforeEach
    public void beforeEach() {
        this.capellaModel = FIXTURE.createCapellaModel();
    }

    @Test
    public void functionalExchangeEndpointsShouldBeFunctionsInOperationalAnalysisPerspective() {
        var rootFunction = this.capellaModel.getOperationalAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var source = creationService.createFunction(rootFunction);
        var target = creationService.createFunction(rootFunction);
        var exchange = creationService.createFunctionalExchange(source, target);

        assertThat(this.service.getFunctionalExchangeCategoryReferencedBy(exchange)).isEqualTo(List.of(source));
        assertThat(this.service.getFunctionalExchangeCategoryIsReferencing(exchange)).isEqualTo(List.of(target));
    }

    @Test
    public void functionalExchangeEndpointsShouldBeFunctionsInSystemAnalysisPerspective() {
        var rootFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var source = creationService.createFunction(rootFunction);
        var target = creationService.createFunction(rootFunction);
        var exchange = creationService.createFunctionalExchange(source, target);

        assertThat(this.service.getFunctionalExchangeCategoryReferencedBy(exchange)).isEqualTo(List.of(source));
        assertThat(this.service.getFunctionalExchangeCategoryIsReferencing(exchange)).isEqualTo(List.of(target));
    }

    @Test
    public void functionalExchangeEndpointsShouldBeFunctionsInLogicalArchitecturePerspective() {
        var rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var source = creationService.createFunction(rootFunction);
        var target = creationService.createFunction(rootFunction);
        var exchange = creationService.createFunctionalExchange(source, target);

        assertThat(this.service.getFunctionalExchangeCategoryReferencedBy(exchange)).isEqualTo(List.of(source));
        assertThat(this.service.getFunctionalExchangeCategoryIsReferencing(exchange)).isEqualTo(List.of(target));
    }

    @Test
    public void functionalExchangeEndpointsShouldBeFunctionsInPhysicalArchitecturePerspective() {
        var rootFunction = this.capellaModel.getPhysicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var source = creationService.createFunction(rootFunction);
        var target = creationService.createFunction(rootFunction);
        var exchange = creationService.createFunctionalExchange(source, target);

        assertThat(this.service.getFunctionalExchangeCategoryReferencedBy(exchange)).isEqualTo(List.of(source));
        assertThat(this.service.getFunctionalExchangeCategoryIsReferencing(exchange)).isEqualTo(List.of(target));
    }

    @Test
    public void flowPortCategoriesShouldBeHiddenForOperationalActivities() {
        var rootActivity = this.capellaModel.getOperationalAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var source = creationService.createFunction(rootActivity);
        var target = creationService.createFunction(rootActivity);
        var exchange = creationService.createFunctionalExchange(source, target);

        assertThat(this.service.getReferencingElementsCategories(target)).containsExactly(INCOMING_FUNCTIONAL_EXCHANGES);
        assertThat(this.service.getReferencedElementsCategories(source)).containsExactly(OUTGOING_FUNCTIONAL_EXCHANGES);
        assertThat(this.service.getReferencingCategoryElements(target, INCOMING_FUNCTIONAL_EXCHANGES)).isEqualTo(List.of(exchange));
        assertThat(this.service.getReferencedCategoryElements(source, OUTGOING_FUNCTIONAL_EXCHANGES)).isEqualTo(List.of(exchange));
    }

    @Test
    public void flowPortCategoriesShouldRemainForSystemFunctions() {
        var rootFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var source = creationService.createFunction(rootFunction);
        var target = creationService.createFunction(rootFunction);
        creationService.createFunctionalExchange(source, target);

        assertThat(this.service.getReferencingElementsCategories(target)).containsExactly(INCOMING_FUNCTIONAL_EXCHANGES, IN_FLOW_PORTS);
        assertThat(this.service.getReferencedElementsCategories(source)).containsExactly(OUTGOING_FUNCTIONAL_EXCHANGES, OUT_FLOW_PORTS);
    }

    @Test
    public void flowPortCategoriesShouldContainPortsForSystemFunctions() {
        var rootFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var source = creationService.createFunction(rootFunction);
        var target = creationService.createFunction(rootFunction);
        var exchange = creationService.createFunctionalExchange(source, target);

        assertThat(this.service.getReferencingCategoryElements(target, IN_FLOW_PORTS)).isEqualTo(List.of(new CommonQueryService().getFunctionalExchangeTarget(exchange)));
        assertThat(this.service.getReferencedCategoryElements(source, OUT_FLOW_PORTS)).isEqualTo(List.of(new CommonQueryService().getFunctionalExchangeSource(exchange)));
    }

    @Test
    public void flowPortCategoriesShouldRemainForLogicalFunctions() {
        var rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var source = creationService.createFunction(rootFunction);
        var target = creationService.createFunction(rootFunction);
        creationService.createFunctionalExchange(source, target);

        assertThat(this.service.getReferencingElementsCategories(target)).containsExactly(INCOMING_FUNCTIONAL_EXCHANGES, IN_FLOW_PORTS);
        assertThat(this.service.getReferencedElementsCategories(source)).containsExactly(OUTGOING_FUNCTIONAL_EXCHANGES, OUT_FLOW_PORTS);
    }

    @Test
    public void flowPortCategoriesShouldContainPortsForLogicalFunctions() {
        var rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var source = creationService.createFunction(rootFunction);
        var target = creationService.createFunction(rootFunction);
        var exchange = creationService.createFunctionalExchange(source, target);

        assertThat(this.service.getReferencingCategoryElements(target, IN_FLOW_PORTS)).isEqualTo(List.of(new CommonQueryService().getFunctionalExchangeTarget(exchange)));
        assertThat(this.service.getReferencedCategoryElements(source, OUT_FLOW_PORTS)).isEqualTo(List.of(new CommonQueryService().getFunctionalExchangeSource(exchange)));
    }

    @Test
    public void flowPortCategoriesShouldRemainForPhysicalFunctions() {
        var rootFunction = this.capellaModel.getPhysicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var source = creationService.createFunction(rootFunction);
        var target = creationService.createFunction(rootFunction);
        creationService.createFunctionalExchange(source, target);

        assertThat(this.service.getReferencingElementsCategories(target)).containsExactly(INCOMING_FUNCTIONAL_EXCHANGES, IN_FLOW_PORTS);
        assertThat(this.service.getReferencedElementsCategories(source)).containsExactly(OUTGOING_FUNCTIONAL_EXCHANGES, OUT_FLOW_PORTS);
    }

    @Test
    public void flowPortCategoriesShouldContainPortsForPhysicalFunctions() {
        var rootFunction = this.capellaModel.getPhysicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var source = creationService.createFunction(rootFunction);
        var target = creationService.createFunction(rootFunction);
        var exchange = creationService.createFunctionalExchange(source, target);

        assertThat(this.service.getReferencingCategoryElements(target, IN_FLOW_PORTS)).isEqualTo(List.of(new CommonQueryService().getFunctionalExchangeTarget(exchange)));
        assertThat(this.service.getReferencedCategoryElements(source, OUT_FLOW_PORTS)).isEqualTo(List.of(new CommonQueryService().getFunctionalExchangeSource(exchange)));
    }

    @Test
    public void flowPortCategoryLabelsShouldUseFunctionPortNames() {
        var function = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();

        assertThat(this.service.getCategoryLabel(function, IN_FLOW_PORTS)).isEqualTo("Function Input Ports");
        assertThat(this.service.getCategoryLabel(function, OUT_FLOW_PORTS)).isEqualTo("Function Output Ports");
    }

    @Test
    public void referencingCategoryLabelsWhenOperationalAnalysisShouldUseOperationalNames() {
        var perspective = this.capellaModel.getOperationalAnalysisPerspective();
        var rootActivity = perspective.getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var activity = creationService.createFunction(rootActivity);
        var actorActivity = creationService.createFunction(rootActivity);
        var entity = creationService.createComponent(perspective.getStructurePackage().getElement());
        var actor = creationService.createActor(perspective.getStructurePackage().getElement());
        this.updateService.setAllocatingComponent(activity, entity);
        this.updateService.setAllocatingComponent(actorActivity, actor);
        var process = creationService.createFunctionalChain(rootActivity, List.of());
        creationService.createFunctionalChainInvolvementFunction(process, activity);

        assertThat(this.service.getReferencingElementsCategories(activity))
                .map(category -> this.service.getCategoryLabel(activity, category))
                .containsExactly("Allocating Operational Entity", "Operational Processes");
        assertThat(this.service.getReferencingElementsCategories(actorActivity))
                .map(category -> this.service.getCategoryLabel(actorActivity, category))
                .containsExactly("Allocating Operational Actor");
        assertThat(this.service.getReferencingCategoryElements(activity, "Allocating Logical Component")).isEqualTo(List.of(entity));
        assertThat(this.service.getReferencingCategoryElements(actorActivity, "Allocating Logical Actor")).isEqualTo(List.of(actor));
        assertThat(this.service.getReferencingCategoryElements(activity, FUNCTIONAL_CHAINS)).isEqualTo(List.of(process));
    }

    @Test
    public void referencingCategoryLabelsWhenSystemAnalysisShouldUseSystemNames() {
        var perspective = this.capellaModel.getSystemAnalysisPerspective();
        var rootFunction = perspective.getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var function = creationService.createFunction(rootFunction);
        var actorFunction = creationService.createFunction(rootFunction);
        var component = creationService.createComponent(perspective.getStructurePackage().getElement());
        var actor = creationService.createActor(perspective.getStructurePackage().getElement());
        this.updateService.setAllocatingComponent(function, component);
        this.updateService.setAllocatingComponent(actorFunction, actor);
        var chain = creationService.createFunctionalChain(rootFunction, List.of());
        creationService.createFunctionalChainInvolvementFunction(chain, function);

        assertThat(this.service.getCategoryLabel(function, INCOMING_FUNCTIONAL_EXCHANGES)).isEqualTo(INCOMING_FUNCTIONAL_EXCHANGES);
        assertThat(this.service.getCategoryLabel(function, OUTGOING_FUNCTIONAL_EXCHANGES)).isEqualTo(OUTGOING_FUNCTIONAL_EXCHANGES);
        assertThat(this.service.getReferencingElementsCategories(function))
                .map(category -> this.service.getCategoryLabel(function, category))
                .containsExactly("Allocating System Component", FUNCTIONAL_CHAINS);
        assertThat(this.service.getReferencingElementsCategories(actorFunction))
                .map(category -> this.service.getCategoryLabel(actorFunction, category))
                .containsExactly("Allocating System Actor");
        assertThat(this.service.getReferencingCategoryElements(function, "Allocating Logical Component")).isEqualTo(List.of(component));
        assertThat(this.service.getReferencingCategoryElements(actorFunction, "Allocating Logical Actor")).isEqualTo(List.of(actor));
        assertThat(this.service.getReferencingCategoryElements(function, FUNCTIONAL_CHAINS)).isEqualTo(List.of(chain));
    }

    @Test
    public void referencingCategoryLabelsWhenLogicalArchitectureShouldUseLogicalNames() {
        var perspective = this.capellaModel.getLogicalArchitecturePerspective();
        var rootFunction = perspective.getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var function = creationService.createFunction(rootFunction);
        var actorFunction = creationService.createFunction(rootFunction);
        var component = creationService.createComponent(perspective.getStructurePackage().getElement());
        var actor = creationService.createActor(perspective.getStructurePackage().getElement());
        this.updateService.setAllocatingComponent(function, component);
        this.updateService.setAllocatingComponent(actorFunction, actor);
        var chain = creationService.createFunctionalChain(rootFunction, List.of());
        creationService.createFunctionalChainInvolvementFunction(chain, function);

        assertThat(this.service.getCategoryLabel(function, INCOMING_FUNCTIONAL_EXCHANGES)).isEqualTo(INCOMING_FUNCTIONAL_EXCHANGES);
        assertThat(this.service.getCategoryLabel(function, OUTGOING_FUNCTIONAL_EXCHANGES)).isEqualTo(OUTGOING_FUNCTIONAL_EXCHANGES);
        assertThat(this.service.getReferencingElementsCategories(function))
                .map(category -> this.service.getCategoryLabel(function, category))
                .containsExactly("Allocating Logical Component", FUNCTIONAL_CHAINS);
        assertThat(this.service.getReferencingElementsCategories(actorFunction))
                .map(category -> this.service.getCategoryLabel(actorFunction, category))
                .containsExactly("Allocating Logical Actor");
        assertThat(this.service.getReferencingCategoryElements(function, "Allocating Logical Component")).isEqualTo(List.of(component));
        assertThat(this.service.getReferencingCategoryElements(actorFunction, "Allocating Logical Actor")).isEqualTo(List.of(actor));
        assertThat(this.service.getReferencingCategoryElements(function, FUNCTIONAL_CHAINS)).isEqualTo(List.of(chain));
    }

    @Test
    public void referencingCategoryLabelsWhenPhysicalArchitectureShouldUsePhysicalNames() {
        var perspective = this.capellaModel.getPhysicalArchitecturePerspective();
        var rootFunction = perspective.getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var function = creationService.createFunction(rootFunction);
        var actorFunction = creationService.createFunction(rootFunction);
        var component = creationService.createComponent(perspective.getStructurePackage().getElement());
        var actor = creationService.createActor(perspective.getStructurePackage().getElement());
        this.updateService.setAllocatingComponent(function, component);
        this.updateService.setAllocatingComponent(actorFunction, actor);
        var chain = creationService.createFunctionalChain(rootFunction, List.of());
        creationService.createFunctionalChainInvolvementFunction(chain, function);

        assertThat(this.service.getCategoryLabel(function, INCOMING_FUNCTIONAL_EXCHANGES)).isEqualTo(INCOMING_FUNCTIONAL_EXCHANGES);
        assertThat(this.service.getCategoryLabel(function, OUTGOING_FUNCTIONAL_EXCHANGES)).isEqualTo(OUTGOING_FUNCTIONAL_EXCHANGES);
        assertThat(this.service.getReferencingElementsCategories(function))
                .map(category -> this.service.getCategoryLabel(function, category))
                .containsExactly("Allocating Physical Component", FUNCTIONAL_CHAINS);
        assertThat(this.service.getReferencingElementsCategories(actorFunction))
                .map(category -> this.service.getCategoryLabel(actorFunction, category))
                .containsExactly("Allocating Physical Actor");
        assertThat(this.service.getReferencingCategoryElements(function, "Allocating Logical Component")).isEqualTo(List.of(component));
        assertThat(this.service.getReferencingCategoryElements(actorFunction, "Allocating Logical Actor")).isEqualTo(List.of(actor));
        assertThat(this.service.getReferencingCategoryElements(function, FUNCTIONAL_CHAINS)).isEqualTo(List.of(chain));
    }


    @Test
    public void functionalExchangeWithoutEndpointsShouldHaveNoEndpointChildren() {
        var exchange = SysmlFactory.eINSTANCE.createFlowUsage();

        assertThat(this.service.getFunctionalExchangeCategoryReferencedBy(exchange)).isEmpty();
        assertThat(this.service.getFunctionalExchangeCategoryIsReferencing(exchange)).isEmpty();
    }

    @Test
    public void incomingExchangeTreeShouldDisplaySourceFunction() {
        // @technical-debt this should be an integration test, see #534
        var rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var source = creationService.createFunction(rootFunction);
        var target = creationService.createFunction(rootFunction);
        var exchange = creationService.createFunctionalExchange(source, target);
        var tree = new ReferencingElementsTreeDescriptionProvider(mock(IIdentityService.class), mock(ILabelService.class),
                mock(IRepresentationMetadataSearchService.class), mock(IRepresentationSearchService.class)).getTreeDescription();
        var variableManager = new VariableManager();
        String category = INCOMING_FUNCTIONAL_EXCHANGES;
        variableManager.put(TreeComponent.ROOT_VARIABLE, target);
        variableManager.put(TreeComponent.ANCESTORS_VARIABLE, List.of());
        variableManager.put(RepresentationVariables.SELF.name(), target);

        assertThat(tree.getChildrenProvider().apply(variableManager)).anyMatch(category::equals);

        variableManager.put(TreeComponent.ANCESTORS_VARIABLE, List.of(target));
        variableManager.put(RepresentationVariables.SELF.name(), category);

        assertThat(tree.getNodeLabelProvider().apply(variableManager)).isEqualTo(INCOMING_FUNCTIONAL_EXCHANGES);
        assertThat(tree.getNodeIdProvider().apply(variableManager)).isEqualTo("category/" + category);
        assertThat(tree.getChildrenProvider().apply(variableManager)).isEqualTo(List.of(exchange));

        variableManager.put(TreeComponent.ANCESTORS_VARIABLE, List.of(target, category));
        variableManager.put(RepresentationVariables.SELF.name(), exchange);

        assertThat(tree.getChildrenProvider().apply(variableManager)).isEqualTo(List.of(source));

        variableManager.put(TreeComponent.ANCESTORS_VARIABLE, List.of(target, category, exchange));
        variableManager.put(RepresentationVariables.SELF.name(), source);

        assertThat(tree.getChildrenProvider().apply(variableManager)).isEmpty();
    }

    @Test
    public void outgoingExchangeTreeShouldDisplayTargetFunction() {
        // @technical-debt this should be an integration test, see #534
        var rootFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var source = creationService.createFunction(rootFunction);
        var target = creationService.createFunction(rootFunction);
        var exchange = creationService.createFunctionalExchange(source, target);
        var tree = new ReferencedElementsTreeDescriptionProvider(mock(IIdentityService.class), mock(ILabelService.class),
                mock(IRepresentationMetadataSearchService.class), mock(IRepresentationSearchService.class)).getTreeDescription();
        var variableManager = new VariableManager();
        String category = OUTGOING_FUNCTIONAL_EXCHANGES;
        variableManager.put(TreeComponent.ROOT_VARIABLE, source);
        variableManager.put(TreeComponent.ANCESTORS_VARIABLE, List.of());
        variableManager.put(RepresentationVariables.SELF.name(), source);

        assertThat(tree.getChildrenProvider().apply(variableManager)).anyMatch(category::equals);

        variableManager.put(TreeComponent.ANCESTORS_VARIABLE, List.of(source));
        variableManager.put(RepresentationVariables.SELF.name(), category);

        assertThat(tree.getNodeLabelProvider().apply(variableManager)).isEqualTo(OUTGOING_FUNCTIONAL_EXCHANGES);
        assertThat(tree.getNodeIdProvider().apply(variableManager)).isEqualTo("category/" + category);
        assertThat(tree.getChildrenProvider().apply(variableManager)).isEqualTo(List.of(exchange));

        variableManager.put(TreeComponent.ANCESTORS_VARIABLE, List.of(source, category));
        variableManager.put(RepresentationVariables.SELF.name(), exchange);

        assertThat(tree.getChildrenProvider().apply(variableManager)).isEqualTo(List.of(target));

        variableManager.put(TreeComponent.ANCESTORS_VARIABLE, List.of(source, category, exchange));
        variableManager.put(RepresentationVariables.SELF.name(), target);

        assertThat(tree.getChildrenProvider().apply(variableManager)).isEmpty();
    }

    @Test
    public void traceabilityCategoriesShouldReflectAddedAndRemovedFunctions() {
        var firstRealizer = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var secondRealizer = new CommonCreationService().createFunction(firstRealizer);
        var realized = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();

        assertThat(this.service.getReferencedElementsCategories(firstRealizer)).doesNotContain(REALIZED);
        assertThat(this.service.getReferencingElementsCategories(realized)).doesNotContain(REALIZING);

        this.updateService.setRealized(firstRealizer, realized);
        this.updateService.setRealized(secondRealizer, realized);

        assertThat(this.service.getReferencedElementsCategories(firstRealizer)).contains(REALIZED);
        assertThat(this.service.getCategoryLabel(firstRealizer, REALIZED)).isEqualTo(REALIZED);
        assertThat(this.service.getReferencedCategoryElements(firstRealizer, REALIZED)).isEqualTo(List.of(realized));
        assertThat(this.service.getReferencingElementsCategories(realized)).contains(REALIZING);
        assertThat(this.service.getCategoryLabel(realized, REALIZING)).isEqualTo(REALIZING);
        assertThat(Set.copyOf(this.service.getReferencingCategoryElements(realized, REALIZING))).isEqualTo(Set.of(firstRealizer, secondRealizer));

        this.updateService.removeRealized(firstRealizer, realized);

        assertThat(this.service.getReferencedElementsCategories(firstRealizer)).doesNotContain(REALIZED);
        assertThat(this.service.getReferencingCategoryElements(realized, REALIZING)).isEqualTo(List.of(secondRealizer));

        this.updateService.removeRealized(secondRealizer, realized);

        assertThat(this.service.getReferencingElementsCategories(realized)).doesNotContain(REALIZING);
        assertThat(this.service.getReferencingCategoryElements(realized, REALIZING)).isEmpty();
    }

    @Test
    public void traceabilityCategoriesShouldIncludeFunctionPorts() {
        var logicalFunction = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var systemFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var creationService = new CommonCreationService();
        var realizerPort = creationService.createFunctionPort(logicalFunction, FeatureDirectionKind.OUT);
        var realizedPort = creationService.createFunctionPort(systemFunction, FeatureDirectionKind.OUT);

        this.updateService.setRealized(realizerPort, realizedPort);

        String realizedCategory = "Realized Function Output Ports";
        String realizingCategory = "Realizing Function Output Ports";
        assertThat(this.service.getReferencedElementsCategories(realizerPort)).contains(realizedCategory);
        assertThat(this.service.getReferencedCategoryElements(realizerPort, realizedCategory)).isEqualTo(List.of(realizedPort));
        assertThat(this.service.getReferencingElementsCategories(realizedPort)).contains(realizingCategory);
        assertThat(this.service.getReferencingCategoryElements(realizedPort, realizingCategory)).isEqualTo(List.of(realizerPort));
    }

    @Test
    public void traceabilityCategoriesWhenRealizationIsRejectedShouldBeAbsent() {
        var systemFunction = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var operationalFunction = this.capellaModel.getOperationalAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var port = new CommonCreationService().createFunctionPort(systemFunction, FeatureDirectionKind.OUT);
        this.updateService.setRealized(port, operationalFunction);

        assertThat(new CommonQueryService().getRealized(port)).isEmpty();
        assertThat(this.service.getReferencedElementsCategories(port)).isEmpty();
        assertThat(this.service.getReferencedCategoryElements(port, "")).isEmpty();
        assertThat(this.service.getReferencedCategoryElements(port, "Realized")).isEmpty();
    }
}
