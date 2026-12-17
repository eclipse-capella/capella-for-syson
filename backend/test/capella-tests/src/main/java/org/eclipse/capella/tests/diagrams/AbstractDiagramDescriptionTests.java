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

package org.eclipse.capella.tests.diagrams;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.eclipse.acceleo.query.ast.Call;
import org.eclipse.acceleo.query.parser.AstResult;
import org.eclipse.acceleo.query.runtime.IQueryEnvironment;
import org.eclipse.acceleo.query.runtime.IService;
import org.eclipse.acceleo.query.runtime.Query;
import org.eclipse.acceleo.query.runtime.QueryParsing;
import org.eclipse.acceleo.query.runtime.ServiceUtils;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.sirius.components.collaborative.diagrams.DiagramServices;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.emf.services.DefaultLabelFeatureProvider;
import org.eclipse.sirius.components.emf.services.api.IDefaultLabelFeatureProvider;
import org.eclipse.sirius.components.interpreter.SimpleCrossReferenceProvider;
import org.eclipse.sirius.components.trees.TreeItem;
import org.eclipse.sirius.components.view.ColorPalette;
import org.eclipse.sirius.components.view.FixedColor;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.ViewFactory;
import org.eclipse.sirius.components.view.ViewPackage;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilder;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.builder.providers.IRepresentationDescriptionProvider;
import org.eclipse.sirius.components.view.diagram.ArrowStyle;
import org.eclipse.sirius.components.view.diagram.DiagramDescription;
import org.eclipse.sirius.components.view.diagram.DiagramElementDescription;
import org.eclipse.sirius.components.view.diagram.DiagramToolSection;
import org.eclipse.sirius.components.view.diagram.EdgeDescription;
import org.eclipse.sirius.components.view.diagram.EdgeTool;
import org.eclipse.sirius.components.view.diagram.HeaderSeparatorDisplayMode;
import org.eclipse.sirius.components.view.diagram.NodeDescription;
import org.eclipse.sirius.components.view.diagram.NodeStyleDescription;
import org.eclipse.sirius.components.view.diagram.NodeTool;
import org.eclipse.sirius.components.view.diagram.NodeToolSection;
import org.eclipse.sirius.components.view.diagram.SynchronizationPolicy;
import org.eclipse.sirius.components.view.emf.CanonicalServices;
import org.eclipse.sirius.components.view.emf.IJavaServiceProvider;
import org.eclipse.syson.sysml.SysmlPackage;
import org.eclipse.syson.sysml.metamodel.helper.EMFUtils;
import org.eclipse.syson.util.SysMLMetamodelHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Checks the structure of the Capella for SysON diagrams.
 * <p>
 * This class cannot be extended directly: subclasses should extend {@link AbstractEditableDiagramDescriptionTests} or
 * {@link AbstractReadOnlyDiagramDescriptionTests} so the tests are tailored to the read-only nature of the diagram.
 *
 * @author gdaniel
 */
public abstract sealed class AbstractDiagramDescriptionTests permits AbstractEditableDiagramDescriptionTests, AbstractReadOnlyDiagramDescriptionTests {

    protected static final String AQL_PREFIX = "aql:";

    private static final String REQUIREMENT_NODE_DESCRIPTION_NAME = "RequirementNodeDescription";

    private static final String DESCRIBES_EDGE_DESCRIPTION_NAME = "DescribesEdgeDescription";

    private static final String DESCRIBES_COLOR_NAME = "DESCRIBES_BACKGROUND_COLOR";

    private static final String DESCRIBES_COLOR_VALUE = "#72496E";

    protected IDefaultLabelFeatureProvider defaultLabelFeatureProvider = new DefaultLabelFeatureProvider();

    protected List<Class<?>> diagramServicesClasses;

    protected DiagramDescription diagramDescription;

    protected Set<String> environmentServices;

    @BeforeEach
    public void setUp() {
        ViewBuilder viewBuilder = new ViewBuilder();
        View view = viewBuilder.build();
        view.getColorPalettes().add(this.createDescribesColorPalette());
        IColorProvider colorProvider = this.getColorProvider(view);
        IRepresentationDescriptionProvider representationDescriptionProvider = this.getRepresentationDescriptionProvider();
        this.diagramDescription = (DiagramDescription) representationDescriptionProvider.create(colorProvider);
        view.getDescriptions().add(this.diagramDescription);
        IJavaServiceProvider serviceProvider = this.getJavaServiceProvider();
        this.diagramServicesClasses = serviceProvider.getServiceClasses(view);
        IQueryEnvironment environment = Query.newEnvironmentWithDefaultServices(new SimpleCrossReferenceProvider());
        this.environmentServices = new HashSet<>();
        // Add all the AQL operations as services
        environment.getLookupEngine().getRegisteredServices().stream()
                .map(IService::getName)
                .forEach(this.environmentServices::add);
        ServiceUtils.getReceiverServices(null, Node.class).stream()
                .map(IService::getName)
                .forEach(this.environmentServices::add);
        ServiceUtils.getReceiverServices(null, TreeItem.class).stream()
                .map(IService::getName)
                .forEach(this.environmentServices::add);
        ServiceUtils.getReceiverServices(null, CanonicalServices.class).stream()
                .map(IService::getName)
                .forEach(this.environmentServices::add);
        ServiceUtils.getReceiverServices(null, DiagramServices.class).stream()
                .map(IService::getName)
                .forEach(this.environmentServices::add);

    }

    protected abstract IColorProvider getColorProvider(View view);

    protected abstract IRepresentationDescriptionProvider getRepresentationDescriptionProvider();

    protected abstract IJavaServiceProvider getJavaServiceProvider();

    @Test
    public void eachNonBorderNodeHasDefaultBorderSizeOfTwo() {
        var nodeDescriptions = EMFUtils.allContainedObjectOfType(this.diagramDescription, NodeDescription.class).toList();
        var borderNodeDescriptions = new HashSet<NodeDescription>();
        nodeDescriptions.forEach(nodeDescription -> {
            borderNodeDescriptions.addAll(nodeDescription.getBorderNodesDescriptions());
            borderNodeDescriptions.addAll(nodeDescription.getReusedBorderNodeDescriptions());
        });

        SoftAssertions softly = new SoftAssertions();
        nodeDescriptions.stream()
                .filter(Predicate.not(this.isCompartment()))
                .filter(Predicate.not(borderNodeDescriptions::contains))
                .forEach(nodeDescription -> softly.assertThat(nodeDescription.getStyle())
                        .as("Default style of node '%s' should have a border size of 2", nodeDescription.getName())
                        .isNotNull()
                        .extracting(NodeStyleDescription::getBorderSize)
                        .isEqualTo(2));

        softly.assertAll();
    }

    @Test
    public void allReusedNodeDescriptionsHaveAContainer() {
        EMFUtils.allContainedObjectOfType(this.diagramDescription, NodeDescription.class).forEach(nodeDescription -> {
            nodeDescription.getReusedChildNodeDescriptions().forEach(reusedChildNodeDescription -> {
                Assertions.assertThat(reusedChildNodeDescription.eContainer())
                        .as("Reused child Node Description '%s' of '%s' has no container. At the very least, FakeNodeDescriptionProvider could contain it."
                                .formatted(reusedChildNodeDescription.getName(), nodeDescription.getName()))
                        .isNotNull();
            });
            nodeDescription.getReusedBorderNodeDescriptions().forEach(reusedBorderNodeDescription -> {
                Assertions.assertThat(reusedBorderNodeDescription.eContainer())
                        .as("Reused border Node Description '%s' of '%s' has no container. At the very least, FakeNodeDescriptionProvider could contain it."
                                .formatted(reusedBorderNodeDescription.getName(), nodeDescription.getName()))
                        .isNotNull();
            });
        });
    }

    @Test
    public void eachNodeToolHasAnIconURL() {
        SoftAssertions softly = new SoftAssertions();
        EMFUtils.allContainedObjectOfType(this.diagramDescription, NodeTool.class)
                .forEach(nodeTool -> this.checkIconURL(nodeTool.getIconURLsExpression(), nodeTool, softly));
        softly.assertAll();
    }

    @Test
    public void eachEdgeToolHasAPaletteWithTools() {
        SoftAssertions softly = new SoftAssertions();
        EMFUtils.allContainedObjectOfType(this.diagramDescription, EdgeTool.class)
                .forEach(edgeTool -> {
                    softly.assertThat(edgeTool.getPalette()).as("Palette in EdgeTool '%s'", edgeTool.getName()).isNotNull();
                    if (edgeTool.getPalette() != null) {
                        softly.assertThat(edgeTool.getPalette().getNodeTools()).as("Tools in EdgeTool '%s'", edgeTool.getName()).isNotEmpty();
                    }
                });
        softly.assertAll();
    }

    @Test
    public void eachAQLServicesIsPublicServiceMethod() {
        SoftAssertions softly = new SoftAssertions();
        EMFUtils.eAllContentStreamWithSelf(this.diagramDescription)
                .forEach(eObject -> {
                    List<String> interpretedExpressions = this.getInterpretedExpressions(eObject);
                    if (!interpretedExpressions.isEmpty()) {
                        interpretedExpressions.stream()
                                .filter(Objects::nonNull)
                                .filter(expression -> !expression.isBlank())
                                .collect(Collectors.toSet())
                                .forEach(expression -> {
                                    if (expression.startsWith(AQL_PREFIX)) {
                                        String expressionBody = expression.substring(AQL_PREFIX.length());
                                        AstResult astResult = QueryParsing.newBuilder().build(expressionBody);
                                        softly.assertThat(astResult.getErrors()).isEmpty();
                                        List<String> calledServices = EMFUtils.allContainedObjectOfType(astResult.getAst(), Call.class)
                                                .map(Call::getServiceName)
                                                .filter(name -> name != null && !name.isBlank())
                                                .toList();
                                        softly.assertThat(calledServices)
                                                .as("Expression %s in %s is not a default environment service or a registered service", expression, this.getDescriptionName(eObject))
                                                .allMatch(serviceName -> this.environmentServices.contains(serviceName) || this.isRegisteredServiceMethod(serviceName));
                                    }
                                });
                    }
                });
        softly.assertAll();
    }

    @Test
    public void eachRequirementNodeHasACompartmentAndDisplaysItsHeaderSeparator() {
        this.diagramDescription.getNodeDescriptions().stream()
                .filter(nodeDescription -> REQUIREMENT_NODE_DESCRIPTION_NAME.equals(nodeDescription.getName()))
                .forEach(this::assertRequirementCompartmentPresentation);
    }

    @Test
    public void eachRequirementDescribesEdgeHasTheCommonPresentation() {
        this.diagramDescription.getEdgeDescriptions().stream()
            .filter(edgeDescription -> DESCRIBES_EDGE_DESCRIPTION_NAME.equals(edgeDescription.getName()))
                .forEach(this::assertRequirementDescribesEdgePresentation);
    }

    @Test
    public void diagramWithUnsynchronizedNodesHasAShowAllContainedElementsTool() {
        boolean hasUnsynchronizedNode = this.diagramDescription.getNodeDescriptions().stream()
                // Requirements are never part of the all contained tree, so we exclude them to ensure there are other nodes that are unsynchronized on the diagram.
                .filter(nodeDescription -> !Objects.equals(SysMLMetamodelHelper.toEClass(nodeDescription.getDomainType()), SysmlPackage.eINSTANCE.getRequirementUsage()))
                .anyMatch(nodeDescription -> nodeDescription.getSynchronizationPolicy() == SynchronizationPolicy.UNSYNCHRONIZED);
        if (hasUnsynchronizedNode) {
            Optional<DiagramToolSection> optionalRelatedElementsToolSection = Optional.ofNullable(this.diagramDescription.getPalette())
                    .stream()
                    .flatMap(diagramPalette -> diagramPalette.getToolSections().stream())
                    .filter(toolSection -> Objects.equals(toolSection.getName(), "Related Elements"))
                    .findFirst();
            assertThat(optionalRelatedElementsToolSection).as("DiagramDescription should have a 'Related Elements' tool section").isPresent();
            assertThat(optionalRelatedElementsToolSection.get().getNodeTools())
                    .as("DiagramDescription should have a 'Show all contained elements'")
                    .anyMatch(nodeTool -> Objects.equals(nodeTool.getName(), "Show all contained elements"));
        }
    }

    @Test
    public void diagramWithoutUnsynchronizedNodeHasNoShowAllContainedElementsTool() {
        boolean hasUnsynchronizedNode = this.diagramDescription.getNodeDescriptions().stream()
                // Requirements are never part of the all contained tree, so we exclude them to ensure there are other nodes that are unsynchronized on the diagram.
                .filter(nodeDescription -> !Objects.equals(SysMLMetamodelHelper.toEClass(nodeDescription.getDomainType()), SysmlPackage.eINSTANCE.getRequirementUsage()))
                .anyMatch(nodeDescription -> nodeDescription.getSynchronizationPolicy() == SynchronizationPolicy.UNSYNCHRONIZED);
        if (!hasUnsynchronizedNode) {
            Optional<DiagramToolSection> optionalRelatedElementsToolSection = Optional.ofNullable(this.diagramDescription.getPalette())
                    .stream()
                    .flatMap(diagramPalette -> diagramPalette.getToolSections().stream())
                    .filter(toolSection -> Objects.equals(toolSection.getName(), "Related Elements"))
                    .findFirst();
            if (optionalRelatedElementsToolSection.isPresent()) {
                assertThat(optionalRelatedElementsToolSection.get().getNodeTools())
                        .as("DiagramDescription should have a 'Show all contained elements'")
                        .noneMatch(nodeTool -> Objects.equals(nodeTool.getName(), "Show all contained elements"));
            }
        }
    }

    @Test
    public void eachNodeWithUnsynchronizedChildNodeDescriptionsHasAShowAllContainedElementsTool() {
        SoftAssertions softly = new SoftAssertions();
        var nodeDescriptions = EMFUtils.allContainedObjectOfType(this.diagramDescription, NodeDescription.class)
                .filter(nodeDescription -> Stream.concat(nodeDescription.getChildrenDescriptions().stream(), nodeDescription.getReusedChildNodeDescriptions().stream())
                        .anyMatch(childNodeDescription -> childNodeDescription.getSynchronizationPolicy() == SynchronizationPolicy.UNSYNCHRONIZED)
                )
                .toList();
        for (NodeDescription nodeDescription : nodeDescriptions) {
            Optional<NodeToolSection> optionalRelatedElementsTool = Optional.ofNullable(nodeDescription.getPalette())
                    .stream()
                    .flatMap(nodePalette -> nodePalette.getToolSections().stream())
                    .filter(toolSection -> Objects.equals(toolSection.getName(), "Related Elements"))
                    .findFirst();
            softly.assertThat(optionalRelatedElementsTool).as("NodeDescription %s should have a 'Related Elements' tool section", this.getDescriptionName(nodeDescription)).isPresent();
            if (optionalRelatedElementsTool.isPresent()) {
                var relatedElementsTool = optionalRelatedElementsTool.get();
                softly.assertThat(relatedElementsTool.getNodeTools())
                        .as("NodeDescription %s should have a 'Show all contained elements'", this.getDescriptionName(nodeDescription))
                        .anyMatch(nodeTool -> Objects.equals(nodeTool.getName(), "Show all contained elements"));
                softly.assertThat(relatedElementsTool.getNodeTools())
                        .as("NodeDescription %s should have a 'Show all contained elements (recursive)'", this.getDescriptionName(nodeDescription))
                        .anyMatch(nodeTool -> Objects.equals(nodeTool.getName(), "Show all contained elements (recursive)"));
            }

        }
        softly.assertAll();
    }

    @Test
    public void eachNodeWithoutUnsynchronizedChildNodeDescriptionHasNoShowAllContainedElementsTool() {
        SoftAssertions softly = new SoftAssertions();
        var nodeDescriptions = EMFUtils.allContainedObjectOfType(this.diagramDescription, NodeDescription.class)
                .filter(nodeDescription -> Stream.concat(nodeDescription.getChildrenDescriptions().stream(), nodeDescription.getReusedChildNodeDescriptions().stream())
                        .noneMatch(childNodeDescription -> childNodeDescription.getSynchronizationPolicy() == SynchronizationPolicy.UNSYNCHRONIZED)
                )
                .toList();
        for (NodeDescription nodeDescription : nodeDescriptions) {
            Optional<NodeToolSection> optionalRelatedElementsTool = Optional.ofNullable(nodeDescription.getPalette())
                    .stream()
                    .flatMap(nodePalette -> nodePalette.getToolSections().stream())
                    .filter(toolSection -> Objects.equals(toolSection.getName(), "Related Elements"))
                    .findFirst();
            if (optionalRelatedElementsTool.isPresent()) {
                // The tool section may be present or not, depending on the other "show ..." tools.
                var relatedElementsTool = optionalRelatedElementsTool.get();
                softly.assertThat(relatedElementsTool.getNodeTools())
                        .as("NodeDescription %s should not have a 'Show all contained elements'", this.getDescriptionName(nodeDescription))
                        .noneMatch(nodeTool -> Objects.equals(nodeTool.getName(), "Show all contained elements"));
                softly.assertThat(relatedElementsTool.getNodeTools())
                        .as("NodeDescription %s should not have a 'Show all contained elements (recursive)'", this.getDescriptionName(nodeDescription))
                        .noneMatch(nodeTool -> Objects.equals(nodeTool.getName(), "Show all contained elements (recursive)"));
            }
        }
        softly.assertAll();
    }

    @Test
    public void eachNonItemNonCompartmentNodeHasAShowAllConnectedElementsTool() {
        // Exclude synchronized diagrams: there is no reason to have related elements tools on them
        if (!this.isSynchronizedDiagram()) {
            // Every node can be connected to a requirement at least.
            SoftAssertions softly = new SoftAssertions();
            var nodeDescriptions = EMFUtils.allContainedObjectOfType(this.diagramDescription, NodeDescription.class)
                    // Exclude compartment and compartment children
                    .filter(nodeDescription -> !this.isCompartment().test(nodeDescription))
                    .filter(nodeDescription -> EMFUtils.getFirstAncestor(NodeDescription.class, nodeDescription,
                            parent -> parent instanceof NodeDescription parentNodeDescription
                                    && this.isCompartment().test(parentNodeDescription)).isEmpty())
                    .toList();
            for (NodeDescription nodeDescription : nodeDescriptions) {
                Optional<NodeToolSection> optionalRelatedElementsTool = Optional.ofNullable(nodeDescription.getPalette())
                        .stream()
                        .flatMap(nodePalette -> nodePalette.getToolSections().stream())
                        .filter(toolSection -> Objects.equals(toolSection.getName(), "Related Elements"))
                        .findFirst();
                softly.assertThat(optionalRelatedElementsTool).as("NodeDescription %s should have a 'Related Elements' tool section", this.getDescriptionName(nodeDescription)).isPresent();
                if (optionalRelatedElementsTool.isPresent()) {
                    var relatedElementsTool = optionalRelatedElementsTool.get();
                    softly.assertThat(relatedElementsTool.getNodeTools())
                            .as("NodeDescription %s should have a 'Show all connected elements'", this.getDescriptionName(nodeDescription))
                            .anyMatch(nodeTool -> Objects.equals(nodeTool.getName(), "Show all connected elements"));
                }
            }
            softly.assertAll();
        }
    }

    private void assertRequirementCompartmentPresentation(NodeDescription requirementNodeDescription) {
        Assertions.assertThat(requirementNodeDescription.getChildrenDescriptions())
                .as("Requirement node should have a compartment")
                .isNotEmpty();
        Assertions.assertThat(requirementNodeDescription.getInsideLabel())
                .as("Requirement node should have an inside label")
                .isNotNull();
        Assertions.assertThat(requirementNodeDescription.getInsideLabel().getStyle().getHeaderSeparatorDisplayMode())
                .isEqualTo(HeaderSeparatorDisplayMode.IF_CHILDREN);
    }

    private void assertRequirementDescribesEdgePresentation(EdgeDescription describesEdgeDescription) {
        Assertions.assertThat(describesEdgeDescription.getCenterLabelExpression())
                .isEmpty();
        Assertions.assertThat(describesEdgeDescription.getStyle().getColor())
                .isInstanceOfSatisfying(FixedColor.class, fixedColor -> {
                    Assertions.assertThat(fixedColor.getName()).isEqualTo(DESCRIBES_COLOR_NAME);
                    Assertions.assertThat(fixedColor.getValue()).isEqualTo(DESCRIBES_COLOR_VALUE);
                });
        Assertions.assertThat(describesEdgeDescription.getStyle().getSourceArrowStyle())
                .isEqualTo(ArrowStyle.NONE);
        Assertions.assertThat(describesEdgeDescription.getStyle().getTargetArrowStyle())
                .isEqualTo(ArrowStyle.INPUT_ARROW);
    }

    private ColorPalette createDescribesColorPalette() {
        var color = ViewFactory.eINSTANCE.createFixedColor();
        color.setName(DESCRIBES_COLOR_NAME);
        color.setValue(DESCRIBES_COLOR_VALUE);
        var colorPalette = ViewFactory.eINSTANCE.createColorPalette();
        colorPalette.getColors().add(color);
        return colorPalette;
    }

    private List<String> getInterpretedExpressions(EObject eObject) {
        return eObject.eClass().getEAllStructuralFeatures().stream()
                .filter(EAttribute.class::isInstance)
                .map(EAttribute.class::cast)
                .filter(attribute -> attribute.getEType() == ViewPackage.Literals.INTERPRETED_EXPRESSION)
                .map(expressionAttribute -> (String) eObject.eGet(expressionAttribute))
                .toList();
    }

    /**
     * Checks if {@code serviceName} is a registered service in the representation's {@link IJavaServiceProvider}.
     * <p>
     * This method only checks for public methods available in registered service classes.
     * </p>
     *
     * @param serviceName
     *            the service to check
     * @return {@code true} if the service matches a publicly available method in a registered service, {@code false}
     *         otherwise
     */
    private boolean isRegisteredServiceMethod(String serviceName) {
        for (Class<?> diagramServiceClass : this.diagramServicesClasses) {
            for (Method method : diagramServiceClass.getMethods()) {
                if (Modifier.isPublic(method.getModifiers())) {
                    if (method.getName().equals(serviceName)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    protected String getDescriptionName(EObject eObject) {
        return this.getContainingDiagramElementDescription(eObject)
                .map(DiagramElementDescription::getName)
                // Use the DiagramDescription name if we can't find any parent DiagramElementDescription, this is the
                // best guess we have.
                .orElse(this.diagramDescription.getName());
    }

    private Optional<DiagramElementDescription> getContainingDiagramElementDescription(EObject eObject) {
        Optional<DiagramElementDescription> result = Optional.empty();
        if (eObject instanceof DiagramElementDescription) {
            result = Optional.of((DiagramElementDescription) eObject);
        } else if (eObject.eContainer() != null) {
            result = this.getContainingDiagramElementDescription(eObject.eContainer());
        }
        return result;
    }

    private void checkIconURL(String iconURLExpression, EObject parent, SoftAssertions softly) {
        softly.assertThat(iconURLExpression).as("Icon URL Expression in %s %s '%s' should not be null", this.getDescriptionName(parent), parent.eClass().getName(), this.getName(parent)).isNotNull();
        if (iconURLExpression != null) {
            if (iconURLExpression.startsWith(AQL_PREFIX)) {
                String aqlExpression = iconURLExpression.substring(AQL_PREFIX.length());
                if (aqlExpression.startsWith("'") && aqlExpression.endsWith("'")) {
                    // The AQL expression is a single string defining the URL of the icon
                    String aqlIconURL = aqlExpression.substring(1, aqlExpression.length() - 1);
                    URL iconURL = AbstractDiagramDescriptionTests.class.getResource(aqlIconURL);
                    softly.assertThat(iconURL)
                            .as("Icon URL Expression %s in %s %s '%s' should reference an existing icon", iconURLExpression, this.getDescriptionName(parent), parent.eClass().getName(),
                                    this.getName(parent))
                            .isNotNull();
                } else {
                    // The AQL expression is an actual expression, we can only check it is not blank
                    softly.assertThat(aqlExpression)
                            .as("Icon URL expression %s in %s %s '%s' should not be blank", iconURLExpression, this.getDescriptionName(parent), parent.eClass().getName(), this.getName(parent))
                            .isNotBlank();
                }
            } else {
                // The icon is provided as a plain string
                URL iconURL = AbstractDiagramDescriptionTests.class.getResource(iconURLExpression);
                softly.assertThat(iconURL).as("Icon URL Expression %s in %s %s '%s' should reference an existing icon", iconURLExpression, this.getDescriptionName(parent), parent.eClass().getName(),
                        this.getName(parent))
                        .isNotNull();
            }
        }
    }

    private String getName(EObject eObject) {
        return this.defaultLabelFeatureProvider.getDefaultLabelEAttribute(eObject)
                .map(eObject::eGet)
                .map(String.class::cast)
                .orElse(eObject.eClass().getName());
    }

    protected Predicate<NodeDescription> isCompartment() {
        return nodeDescription -> nodeDescription.getName() != null && nodeDescription.getName().contains("Compartment");
    }

    protected boolean isSynchronizedDiagram() {
        return EMFUtils.allContainedObjectOfType(this.diagramDescription, NodeDescription.class)
                .allMatch(nodeDescription -> nodeDescription.getSynchronizationPolicy() == SynchronizationPolicy.SYNCHRONIZED);
    }
}
