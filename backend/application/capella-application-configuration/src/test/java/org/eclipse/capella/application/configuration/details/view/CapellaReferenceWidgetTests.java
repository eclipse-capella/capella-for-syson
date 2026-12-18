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
package org.eclipse.capella.application.configuration.details.view;

import static org.assertj.core.api.Assertions.assertThat;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_ALLOCATED_FUNCTION_PORTS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_SOURCE;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_TARGET;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import org.eclipse.capella.application.configuration.details.view.referencewidget.AllocatedFunctionPortsReferenceWidgetProvider;
import org.eclipse.capella.application.configuration.details.view.referencewidget.AllocatedFunctionReferenceWidgetProvider;
import org.eclipse.capella.application.configuration.details.view.referencewidget.AllocatedFunctionalExchangesReferenceWidgetProvider;
import org.eclipse.capella.application.configuration.details.view.referencewidget.CapellaReferenceWidgetBehaviorConverter;
import org.eclipse.capella.application.configuration.details.view.referencewidget.CapellaReferenceWidgetHandler;
import org.eclipse.capella.application.configuration.details.view.referencewidget.CapellaReferenceWidgetPropertiesConverter;
import org.eclipse.capella.application.configuration.details.view.referencewidget.ComponentExchangeComponentsReferenceWidgetProvider;
import org.eclipse.capella.application.configuration.details.view.referencewidget.FunctionalExchangeFunctionsReferenceWidgetProvider;
import org.eclipse.capella.application.configuration.details.view.referencewidget.ICapellaReferenceWidgetProvider;
import org.eclipse.capella.application.configuration.details.view.referencewidget.RealizedReferenceWidgetProvider;
import org.eclipse.capella.application.configuration.details.view.referencewidget.RealizingReferenceWidgetProvider;
import org.eclipse.capella.common.view.services.CapellaImagePathsService;
import org.eclipse.capella.model.transverse.services.ArcadiaReferenceLabelService;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.capella.model.transverse.services.CommonUpdateService;
import org.eclipse.capella.tests.fixtures.CapellaModel;
import org.eclipse.capella.tests.fixtures.SemanticDataTestFixture;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.impl.ResourceImpl;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.sirius.components.collaborative.widget.reference.ReferenceWidgetDescriptor;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IFeedbackMessageService;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.sirius.components.core.api.ILabelService;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.eclipse.sirius.components.core.api.IReadOnlyObjectPredicate;
import org.eclipse.sirius.components.core.api.IRepresentationDescriptionSearchService;
import org.eclipse.sirius.components.emf.services.api.IEMFKindService;
import org.eclipse.sirius.components.forms.description.AbstractControlDescription;
import org.eclipse.sirius.components.forms.description.FlexboxContainerDescription;
import org.eclipse.sirius.components.forms.description.FormDescription;
import org.eclipse.sirius.components.forms.description.IfDescription;
import org.eclipse.sirius.components.interpreter.AQLInterpreter;
import org.eclipse.sirius.components.representations.Failure;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.Success;
import org.eclipse.sirius.components.representations.VariableManager;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.ViewFactory;
import org.eclipse.sirius.components.view.emf.form.FormIdProvider;
import org.eclipse.sirius.components.view.emf.form.ViewFormDescriptionConverter;
import org.eclipse.sirius.components.view.emf.form.api.IViewFormDescriptionSearchService;
import org.eclipse.sirius.components.view.emf.form.converters.GroupDescriptionConverter;
import org.eclipse.sirius.components.view.emf.form.converters.PageDescriptionConverter;
import org.eclipse.sirius.components.view.emf.form.converters.formelements.ComposedFormElementDescriptionConverter;
import org.eclipse.sirius.components.view.emf.form.converters.widgets.RadioDescriptionConverter;
import org.eclipse.sirius.components.view.emf.form.converters.widgets.RichTextDescriptionConverter;
import org.eclipse.sirius.components.view.emf.form.converters.widgets.SelectDescriptionConverter;
import org.eclipse.sirius.components.view.emf.form.converters.widgets.TextfieldDescriptionConverter;
import org.eclipse.sirius.components.view.emf.form.converters.widgets.api.IWidgetDescriptionConverter;
import org.eclipse.sirius.components.view.emf.operations.ChangeContextOperationHandler;
import org.eclipse.sirius.components.view.emf.operations.OperationExecutor;
import org.eclipse.sirius.components.view.emf.widget.reference.ReferenceWidgetDescriptionConverter;
import org.eclipse.sirius.components.view.form.FormFactory;
import org.eclipse.sirius.components.view.widget.reference.ReferenceFactory;
import org.eclipse.sirius.components.widget.reference.ReferenceWidget;
import org.eclipse.sirius.components.widget.reference.ReferenceWidgetClearButtonComponent;
import org.eclipse.sirius.components.widget.reference.ReferenceWidgetClearButtonComponentProps;
import org.eclipse.sirius.components.widget.reference.ReferenceWidgetComponent;
import org.eclipse.sirius.components.widget.reference.ReferenceWidgetComponentProps;
import org.eclipse.sirius.components.widget.reference.ReferenceWidgetDescription;
import org.eclipse.sirius.web.application.editingcontext.EditingContext;
import org.eclipse.syson.sysml.FeatureDirectionKind;
import org.eclipse.syson.sysml.PartUsage;
import org.eclipse.syson.sysml.SysmlFactory;
import org.eclipse.syson.sysml.SysmlPackage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Exercises conversion, rendering and reference events with the Sirius Web reference widget API.
 *
 * @author tbezierslafosse
 */
public class CapellaReferenceWidgetTests {

    private static final SemanticDataTestFixture SEMANTIC_DATA_TEST_FIXTURE = new SemanticDataTestFixture();

    private final IIdentityService identityService = mock(IIdentityService.class);

    private final IObjectSearchService objectSearchService = mock(IObjectSearchService.class);

    private final IViewFormDescriptionSearchService viewFormDescriptionSearchService = mock(IViewFormDescriptionSearchService.class);

    private CapellaReferenceWidgetHandler handler;

    private final FormDescription formDescription = mock(FormDescription.class);

    private final IEditingContext editingContext = mock(IEditingContext.class);

    private final CommonQueryService queryService = new CommonQueryService();

    private CapellaModel capellaModel;

    private ReferenceWidgetDescriptionConverter referenceConverter;

    private ViewFormDescriptionConverter formConverter;

    private final AQLInterpreter interpreter = new AQLInterpreter(List.of(CommonQueryService.class, CommonUpdateService.class, ArcadiaReferenceLabelService.class), List.of(),
            List.of(SysmlPackage.eINSTANCE));

    @BeforeEach
    public void setUp() {
        this.capellaModel = SEMANTIC_DATA_TEST_FIXTURE.createCapellaModel();
        when(this.identityService.getId(any())).thenAnswer(invocation -> EcoreUtil.getURI(invocation.getArgument(0, EObject.class)).toString());
        var feedback = mock(IFeedbackMessageService.class);
        var labels = mock(ILabelService.class);
        var kinds = mock(IEMFKindService.class);
        when(kinds.getKind(any(EClass.class))).thenReturn("sysml::Element");
        IReadOnlyObjectPredicate readOnly = object -> false;
        var operations = new OperationExecutor(List.of(new ChangeContextOperationHandler()));
        List<ICapellaReferenceWidgetProvider> providers = List.of(new RealizedReferenceWidgetProvider(), new RealizingReferenceWidgetProvider(),
                new AllocatedFunctionPortsReferenceWidgetProvider(), new AllocatedFunctionReferenceWidgetProvider(), new AllocatedFunctionalExchangesReferenceWidgetProvider(),
                new FunctionalExchangeFunctionsReferenceWidgetProvider(), new ComponentExchangeComponentsReferenceWidgetProvider());
        var properties = new CapellaReferenceWidgetPropertiesConverter(this.identityService, readOnly, labels, kinds, providers, new CapellaImagePathsService(labels));
        var behavior = new CapellaReferenceWidgetBehaviorConverter(feedback);
        this.handler = new CapellaReferenceWidgetHandler(this.objectSearchService, this.viewFormDescriptionSearchService, providers);
        var ids = new FormIdProvider(this.identityService);
        this.referenceConverter = new ReferenceWidgetDescriptionConverter(ids, properties, behavior);
        List<IWidgetDescriptionConverter> widgets = List.of(this.referenceConverter,
                new TextfieldDescriptionConverter(this.identityService, readOnly, operations, feedback, ids),
                new RichTextDescriptionConverter(this.identityService, readOnly, operations, feedback, ids),
                new SelectDescriptionConverter(this.identityService, readOnly, this.objectSearchService, labels, operations, feedback, ids),
                new RadioDescriptionConverter(this.identityService, readOnly, this.objectSearchService, operations, feedback, ids));
        var composed = new ComposedFormElementDescriptionConverter(this.identityService, readOnly, ids, widgets);
        var groups = new GroupDescriptionConverter(this.identityService, ids, widgets, composed);
        this.formConverter = new ViewFormDescriptionConverter(this.identityService, ids, new PageDescriptionConverter(groups, ids, this.identityService, widgets));
    }

    @Test
    public void getReferenceOptionsWhenAllocatingFunctionsShouldOnlyOfferNonRootUnallocatedFunctionsFromTheSamePerspective() {
        var provider = new AllocatedFunctionReferenceWidgetProvider();
        var description = ReferenceFactory.eINSTANCE.createReferenceWidgetDescription();
        var creation = new CommonCreationService();
        var perspectives = List.of(this.capellaModel.getOperationalAnalysisPerspective(), this.capellaModel.getSystemAnalysisPerspective(),
                this.capellaModel.getLogicalArchitecturePerspective(), this.capellaModel.getPhysicalArchitecturePerspective());

        assertThat(perspectives).allSatisfy(perspective -> {
            var rootFunction = perspective.getFunctionsPackage().getRootFunction().getElement();
            var component = creation.createComponent(perspective.getStructurePackage().getElement());
            var otherComponent = creation.createComponent(perspective.getStructurePackage().getElement());
            creation.createFunction(component);
            creation.createFunction(otherComponent);
            var unallocated = creation.createFunction(rootFunction);
            var variables = new VariableManager();
            variables.put(RepresentationVariables.SELF.name(), component);

            assertThat(provider.getReferenceOptions(description, this.interpreter, variables)).isEqualTo(List.of(unallocated));
        });
    }

    @Test
    public void getReferenceValueWhenFunctionalExchangeShouldReturnFunctionsInEveryPerspective() {
        var provider = new FunctionalExchangeFunctionsReferenceWidgetProvider();
        var description = ReferenceFactory.eINSTANCE.createReferenceWidgetDescription();
        var creationService = new CommonCreationService();
        var labelService = new ArcadiaReferenceLabelService();
        var rootFunctions = List.of(
                this.capellaModel.getOperationalAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement(),
                this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement(),
                this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement(),
                this.capellaModel.getPhysicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement());

        assertThat(rootFunctions).allSatisfy(rootFunction -> {
            var source = creationService.createFunction(rootFunction);
            var target = creationService.createFunction(rootFunction);
            var exchange = creationService.createFunctionalExchange(source, target);
            var variables = new VariableManager();
            variables.put(RepresentationVariables.SELF.name(), exchange);

            description.setReferenceNameExpression(ARCADIA_SOURCE);
            assertThat(provider.getReferenceValue(description, this.interpreter, variables)).isEqualTo(List.of(source));
            assertThat(labelService.getReferenceLabel(exchange, ARCADIA_SOURCE)).isEqualTo("Source");
            description.setReferenceNameExpression(ARCADIA_TARGET);
            assertThat(provider.getReferenceValue(description, this.interpreter, variables)).isEqualTo(List.of(target));
            assertThat(labelService.getReferenceLabel(exchange, ARCADIA_TARGET)).isEqualTo("Target");
        });
    }

    @Test
    public void getReferenceValueWhenComponentExchangeShouldReturnComponentsInEveryPerspective() {
        var provider = new ComponentExchangeComponentsReferenceWidgetProvider();
        var description = ReferenceFactory.eINSTANCE.createReferenceWidgetDescription();
        var creationService = new CommonCreationService();
        var labelService = new ArcadiaReferenceLabelService();
        var systemStructure = this.capellaModel.getSystemAnalysisPerspective().getStructurePackage().getElement();
        var structures = List.of(
                this.capellaModel.getOperationalAnalysisPerspective().getStructurePackage().getElement(),
                systemStructure,
                this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement(),
                this.capellaModel.getPhysicalArchitecturePerspective().getStructurePackage().getElement());

        assertThat(structures).allSatisfy(structure -> {
            PartUsage source;
            PartUsage target;
            if (structure == systemStructure) {
                source = this.queryService.getRootSystem(structure).orElseThrow();
                target = creationService.createActor(structure);
            } else {
                source = creationService.createComponent(structure);
                target = creationService.createComponent(structure);
            }
            var exchange = creationService.createComponentExchange(source, target);
            var variables = new VariableManager();
            variables.put(RepresentationVariables.SELF.name(), exchange);

            description.setReferenceNameExpression(ARCADIA_SOURCE);
            assertThat(provider.handleRemove(description, exchange, source)).isInstanceOf(Failure.class);
            assertThat(provider.handleClear(description, exchange)).isInstanceOf(Failure.class);
            assertThat(provider.getReferenceValue(description, this.interpreter, variables)).isEqualTo(List.of(source));
            assertThat(labelService.getReferenceLabel(exchange, ARCADIA_SOURCE)).isEqualTo("Source");
            description.setReferenceNameExpression(ARCADIA_TARGET);
            assertThat(provider.getReferenceValue(description, this.interpreter, variables)).isEqualTo(List.of(target));
            assertThat(labelService.getReferenceLabel(exchange, ARCADIA_TARGET)).isEqualTo("Target");
            assertThat(provider.getType()).isEqualTo(SysmlPackage.eINSTANCE.getPartUsage());
            assertThat(provider.getReferenceOptions(description, this.interpreter, variables).containsAll(List.of(source, target))).isTrue();
        });
    }

    @Test
    public void getReferenceValueWhenExchangeHasNoEndpointsShouldReturnEmptyValues() {
        var description = ReferenceFactory.eINSTANCE.createReferenceWidgetDescription();
        var variables = new VariableManager();
        var functionalProvider = new FunctionalExchangeFunctionsReferenceWidgetProvider();
        variables.put(RepresentationVariables.SELF.name(), SysmlFactory.eINSTANCE.createFlowUsage());
        description.setReferenceNameExpression(ARCADIA_SOURCE);
        assertThat(functionalProvider.getReferenceValue(description, this.interpreter, variables)).isEmpty();
        description.setReferenceNameExpression(ARCADIA_TARGET);
        assertThat(functionalProvider.getReferenceValue(description, this.interpreter, variables)).isEmpty();

        var componentProvider = new ComponentExchangeComponentsReferenceWidgetProvider();
        variables.put(RepresentationVariables.SELF.name(), SysmlFactory.eINSTANCE.createInterfaceUsage());
        description.setReferenceNameExpression(ARCADIA_SOURCE);
        assertThat(componentProvider.getReferenceValue(description, this.interpreter, variables)).isEmpty();
        description.setReferenceNameExpression(ARCADIA_TARGET);
        assertThat(componentProvider.getReferenceValue(description, this.interpreter, variables)).isEmpty();
    }

    @Test
    public void convertDetailsViewShouldBuildAllReferenceWidgets() {
        var context = mock(EditingContext.class);
        List<View> views = new ArrayList<>();
        when(context.getViews()).thenReturn(views);
        new CapellaDetailsViewDescriptionProvider().preProcess(context);
        var form = (org.eclipse.sirius.components.view.form.FormDescription) views.getFirst().getDescriptions().getFirst();
        var converted = (FormDescription) this.formConverter.convert(form, List.of(), this.interpreter).representationDescription();
        var search = mock(IRepresentationDescriptionSearchService.class);
        when(search.findAll(context)).thenReturn(Map.of(converted.getId(), converted));
        var pages = new CapellaDetailsViewProvider(search).getPageDescriptions(context);
        var references = pages.stream().flatMap(page -> page.getGroupDescriptions().stream())
                .flatMap(group -> group.getControlDescriptions().stream()).flatMap(this::getReferences).toList();
        assertThat(references).isNotEmpty().allSatisfy(reference -> {
            assertThat(reference.getReferenceNameProvider().apply(new VariableManager())).startsWith(ICapellaReferenceWidgetProvider.CAPELLA_REF_WIDGET_PREFIX);
            assertThat(reference.getSelectableProvider()).isNotNull();
            assertThat(reference.getRemovableProvider()).isNotNull();
        });

        var sourceWidgets = references.stream()
                .filter(reference -> (ICapellaReferenceWidgetProvider.CAPELLA_REF_WIDGET_PREFIX + ARCADIA_SOURCE).equals(reference.getReferenceNameProvider().apply(new VariableManager())))
                .toList();
        var targetWidgets = references.stream()
                .filter(reference -> (ICapellaReferenceWidgetProvider.CAPELLA_REF_WIDGET_PREFIX + ARCADIA_TARGET).equals(reference.getReferenceNameProvider().apply(new VariableManager())))
                .toList();
        assertThat(sourceWidgets).hasSize(2);
        assertThat(targetWidgets).hasSize(2);
        var creationService = new CommonCreationService();
        var perspective = this.capellaModel.getLogicalArchitecturePerspective();
        var rootFunction = perspective.getFunctionsPackage().getRootFunction().getElement();
        var sourceFunction = creationService.createFunction(rootFunction);
        var targetFunction = creationService.createFunction(rootFunction);
        var sourceComponent = creationService.createComponent(perspective.getStructurePackage().getElement());
        var targetComponent = creationService.createComponent(perspective.getStructurePackage().getElement());
        var endpointsByExchange = Map.of(
                creationService.createFunctionalExchange(sourceFunction, targetFunction), List.of(sourceFunction, targetFunction),
                creationService.createComponentExchange(sourceComponent, targetComponent), List.of(sourceComponent, targetComponent));
        assertThat(endpointsByExchange).allSatisfy((exchange, endpoints) -> {
            var variables = new VariableManager();
            variables.put(RepresentationVariables.SELF.name(), exchange);
            assertThat(sourceWidgets).allSatisfy(widget -> {
                assertThat(widget.getLabelProvider().apply(variables)).isEqualTo("Source");
                assertThat(widget.getIsReadOnlyProvider().apply(variables)).isTrue();
            });
            assertThat(targetWidgets).allSatisfy(widget -> {
                assertThat(widget.getLabelProvider().apply(variables)).isEqualTo("Target");
                assertThat(widget.getIsReadOnlyProvider().apply(variables)).isTrue();
            });
            assertThat(sourceWidgets.stream().flatMap(widget -> widget.getItemsProvider().apply(variables).stream()).toList()).isEqualTo(List.of(endpoints.getFirst()));
            assertThat(targetWidgets.stream().flatMap(widget -> widget.getItemsProvider().apply(variables).stream()).toList()).isEqualTo(List.of(endpoints.getLast()));
        });
    }

    @Test
    public void addRemoveAndClearShouldMaintainRealizedAndInverseReferences() {
        var realizer = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var realized = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var second = new CommonCreationService().createFunction(realized);
        when(this.objectSearchService.getObject(this.editingContext, "first")).thenReturn(Optional.of(realized));
        when(this.objectSearchService.getObject(this.editingContext, "second")).thenReturn(Optional.of(second));
        var description = this.convert(RealizedReferenceWidgetProvider.WIDGET_NAME, "realized", "aql:true");
        var widget = this.render(description, realizer);

        assertThat(this.handler.add(this.editingContext, this.formDescription, widget, List.of("first"))).isInstanceOf(Success.class);
        assertThat(this.handler.add(this.editingContext, this.formDescription, widget, List.of("second"))).isInstanceOf(Success.class);
        assertThat(this.queryService.getRealized(realizer)).containsExactly(second, realized);
        assertThat(this.queryService.getRealizing(realized)).contains(realizer);
        assertThat(this.queryService.getRealizing(second)).contains(realizer);

        assertThat(this.handler.remove(this.editingContext, this.formDescription, widget, "first")).isInstanceOf(Success.class);
        assertThat(this.queryService.getRealized(realizer)).containsExactly(second);
        assertThat(this.queryService.getRealizing(realized)).doesNotContain(realizer);

        assertThat(this.handler.clear(this.editingContext, this.formDescription, widget)).isInstanceOf(Success.class);
        assertThat(this.queryService.getRealized(realizer)).isEmpty();
        assertThat(this.queryService.getRealizing(second)).doesNotContain(realizer);
    }

    @Test
    public void addWhenSelectingSeveralValuesShouldPreserveExistingReferences() {
        var realizer = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var realized = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        var creation = new CommonCreationService();
        var second = creation.createFunction(realized);
        var third = creation.createFunction(realized);
        new CommonUpdateService().setRealized(realizer, realized);
        when(this.objectSearchService.getObject(this.editingContext, this.identityService.getId(realized))).thenReturn(Optional.of(realized));
        when(this.objectSearchService.getObject(this.editingContext, "second")).thenReturn(Optional.of(second));
        when(this.objectSearchService.getObject(this.editingContext, "third")).thenReturn(Optional.of(third));
        var widget = this.render(this.convert(RealizedReferenceWidgetProvider.WIDGET_NAME, "realized", "aql:true"), realizer);

        assertThat(this.handler.add(this.editingContext, this.formDescription, widget, List.of("second", "third", "second"))).isInstanceOf(Success.class);
        assertThat(this.queryService.getRealized(realizer)).containsExactly(realized, second, third);
        assertThat(this.queryService.getRealizing(realized)).contains(realizer);
        assertThat(this.queryService.getRealizing(second)).contains(realizer);
        assertThat(this.queryService.getRealizing(third)).contains(realizer);
    }

    @Test
    public void clearShouldRemoveAllocatedFunctionPortsWithoutDeletingTheirTargets() {
        var creation = new CommonCreationService();
        var component = creation.createComponent(this.capellaModel.getLogicalArchitecturePerspective().getStructurePackage().getElement());
        var port = creation.createComponentPort(component, FeatureDirectionKind.IN);
        var function = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var functionPort = creation.createFunctionPort(function, FeatureDirectionKind.IN);
        when(this.objectSearchService.getObject(this.editingContext, "port")).thenReturn(Optional.of(functionPort));
        var description = this.convert(AllocatedFunctionPortsReferenceWidgetProvider.WIDGET_NAME, ARCADIA_ALLOCATED_FUNCTION_PORTS, "aql:true");
        var widget = this.render(description, port);

        assertThat(this.handler.add(this.editingContext, this.formDescription, widget, List.of("port"))).isInstanceOf(Success.class);
        assertThat(this.queryService.getFeatureReferenceValue(port, ARCADIA_ALLOCATED_FUNCTION_PORTS)).containsExactly(functionPort);
        assertThat(this.handler.clear(this.editingContext, this.formDescription, widget)).isInstanceOf(Success.class);
        assertThat(this.queryService.getFeatureReferenceValue(port, ARCADIA_ALLOCATED_FUNCTION_PORTS)).isEmpty();
        assertThat(functionPort.eContainer()).isNotNull();
    }

    @Test
    public void addWhenAnIdIsMissingShouldLeaveTheModelUnchanged() {
        var realizer = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var realized = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        when(this.objectSearchService.getObject(this.editingContext, "valid")).thenReturn(Optional.of(realized));
        var widget = this.render(this.convert(RealizedReferenceWidgetProvider.WIDGET_NAME, "realized", "aql:true"), realizer);

        assertThat(this.handler.add(this.editingContext, this.formDescription, widget, List.of("valid", "missing"))).isInstanceOf(Failure.class);
        assertThat(this.queryService.getRealized(realizer)).isEmpty();
        assertThat(this.queryService.getRealizing(realized)).doesNotContain(realizer);
    }

    @Test
    public void addWhenSelectionIsEmptyShouldPreserveExistingValues() {
        var realizer = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var realized = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        new CommonUpdateService().setRealized(realizer, realized);
        var widget = this.render(this.convert(RealizedReferenceWidgetProvider.WIDGET_NAME, "realized", "aql:true"), realizer);

        assertThat(this.handler.add(this.editingContext, this.formDescription, widget, List.of())).isInstanceOf(Success.class);
        assertThat(this.queryService.getRealized(realizer)).containsExactly(realized);
    }

    @Test
    public void addAndClearWhenReadOnlyShouldRejectChanges() {
        var realizer = this.capellaModel.getLogicalArchitecturePerspective().getFunctionsPackage().getRootFunction().getElement();
        var realized = this.capellaModel.getSystemAnalysisPerspective().getFunctionsPackage().getRootFunction().getElement();
        new CommonUpdateService().setRealized(realizer, realized);
        var widget = this.render(this.convert(RealizingReferenceWidgetProvider.WIDGET_NAME, "realizing", "aql:false"), realized);

        assertThat(widget.isReadOnly()).isTrue();
        assertThat(this.handler.add(this.editingContext, this.formDescription, widget, List.of("other"))).isInstanceOf(Failure.class);
        assertThat(this.handler.clear(this.editingContext, this.formDescription, widget)).isInstanceOf(Failure.class);
        assertThat(this.queryService.getRealizing(realized)).containsExactly(realizer);
    }

    @Test
    public void ordinaryWidgetsShouldRemainAvailableToSiriusWeb() {
        var widget = mock(ReferenceWidget.class);
        when(widget.getReferenceName()).thenReturn("ownedRelationship");
        assertThat(this.handler.canHandle(this.editingContext, this.formDescription, widget)).isFalse();
        when(widget.getReferenceName()).thenReturn(ICapellaReferenceWidgetProvider.CAPELLA_REF_WIDGET_PREFIX + "realized");
        assertThat(this.handler.canHandle(this.editingContext, this.formDescription, widget)).isTrue();
    }

    private ReferenceWidgetDescription convert(String widgetName, String referenceName, String enabled) {
        var view = ReferenceFactory.eINSTANCE.createReferenceWidgetDescription();
        view.setName(ICapellaReferenceWidgetProvider.CAPELLA_REF_WIDGET_PREFIX + widgetName);
        view.setLabelExpression("Reference");
        view.setReferenceNameExpression(referenceName);
        view.setReferenceOwnerExpression("aql:self");
        view.setIsEnabledExpression(enabled);
        var add = ReferenceFactory.eINSTANCE.createReferenceWidgetAdd();
        view.setAdd(add);
        view.setRemove(ReferenceFactory.eINSTANCE.createReferenceWidgetRemove());
        view.setClearButton(ReferenceFactory.eINSTANCE.createReferenceWidgetClearButtonDescription());
        var rootView = ViewFactory.eINSTANCE.createView();
        var form = FormFactory.eINSTANCE.createFormDescription();
        var page = FormFactory.eINSTANCE.createPageDescription();
        var group = FormFactory.eINSTANCE.createGroupDescription();
        rootView.getDescriptions().add(form);
        form.getPages().add(page);
        page.getGroups().add(group);
        group.getChildren().add(view);
        new ResourceImpl(URI.createURI("sirius:///reference-test")).getContents().add(rootView);
        var converted = (ReferenceWidgetDescription) this.referenceConverter.convert(view, this.interpreter).orElseThrow();
        when(this.viewFormDescriptionSearchService.findFormElementDescriptionById(this.editingContext, converted.getId())).thenReturn(Optional.of(view));
        return converted;
    }

    private ReferenceWidget render(ReferenceWidgetDescription description, EObject owner) {
        when(this.objectSearchService.getObject(this.editingContext, this.identityService.getId(owner))).thenReturn(Optional.of(owner));
        var variables = new VariableManager();
        variables.put(RepresentationVariables.SELF.name(), owner);
        var element = new ReferenceWidgetComponent(new ReferenceWidgetComponentProps(variables, description)).render();
        var descriptor = new ReferenceWidgetDescriptor();
        List<Object> children = new ArrayList<>();
        // The clear action is exposed by a rendered child, not by the widget's props alone.
        for (var child : element.getProps().getChildren()) {
            if (child.getProps() instanceof ReferenceWidgetClearButtonComponentProps clearButtonProps) {
                var button = new ReferenceWidgetClearButtonComponent(clearButtonProps).render();
                descriptor.instanciate((String) button.getType(), button.getProps(), List.of()).ifPresent(children::add);
            }
        }
        return (ReferenceWidget) descriptor.instanciate((String) element.getType(), element.getProps(), children).orElseThrow();
    }

    private Stream<ReferenceWidgetDescription> getReferences(AbstractControlDescription control) {
        Stream<ReferenceWidgetDescription> references = Stream.empty();
        if (control instanceof ReferenceWidgetDescription reference) {
            references = Stream.of(reference);
        } else if (control instanceof IfDescription conditional) {
            references = conditional.getControlDescriptions().stream().flatMap(this::getReferences);
        } else if (control instanceof FlexboxContainerDescription container) {
            references = container.getChildren().stream().flatMap(this::getReferences);
        }
        return references;
    }
}
