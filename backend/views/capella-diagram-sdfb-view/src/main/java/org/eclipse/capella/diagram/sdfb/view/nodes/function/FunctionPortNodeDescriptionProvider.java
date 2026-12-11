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

package org.eclipse.capella.diagram.sdfb.view.nodes.function;

import java.util.List;

import org.eclipse.capella.common.view.diagram.nodes.AbstractNodeDescriptionProvider;
import org.eclipse.capella.common.view.diagram.nodes.ImageNodeStyleDescriptionProvider;
import org.eclipse.capella.diagram.sdfb.view.SDFBViewConstants;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.diagram.ConditionalNodeStyle;
import org.eclipse.sirius.components.view.diagram.DiagramDescription;
import org.eclipse.sirius.components.view.diagram.NodeDescription;
import org.eclipse.sirius.components.view.diagram.NodeStyleDescription;
import org.eclipse.sirius.components.view.diagram.SynchronizationPolicy;
import org.eclipse.sirius.components.view.diagram.UserResizableDirection;
import org.eclipse.syson.sysml.SysmlPackage;
import org.eclipse.syson.util.ServiceMethod;
import org.eclipse.syson.util.SysMLMetamodelHelper;
import org.eclipse.syson.util.ViewConstants;

/**
 * Describes a synchronized Function Port on the border of its owning Function.
 *
 * @author vblainobeo
 */
public class FunctionPortNodeDescriptionProvider extends AbstractNodeDescriptionProvider {

    public static final String NODE_DESCRIPTION_NAME = "SDFBFunctionPortNodeDescription";

    public static final String INPUT_ICON = "icons/full/obj16/FunctionInputPort.svg";

    public static final String OUTPUT_ICON = "icons/full/obj16/FunctionOutputPort.svg";

    private final ImageNodeStyleDescriptionProvider imageNodeStyleDescriptionProvider = new ImageNodeStyleDescriptionProvider();

    public FunctionPortNodeDescriptionProvider(IColorProvider colorProvider) {
        super(colorProvider);
    }

    @Override
    public NodeDescription create() {
        var domainType = SysMLMetamodelHelper.buildQualifiedName(SysmlPackage.eINSTANCE.getFeature());
        return this.diagramBuilderHelper.newNodeDescription()
                .name(NODE_DESCRIPTION_NAME)
                .domainType(domainType)
                .semanticCandidatesExpression(ServiceMethod.of0(CommonQueryService::getFunctionPorts).aqlSelf())
                .synchronizationPolicy(SynchronizationPolicy.SYNCHRONIZED)
                .defaultHeightExpression("10")
                .defaultWidthExpression("10")
                .userResizable(UserResizableDirection.NONE)
                .style(this.createPortUnsetNodeStyle())
                .conditionalStyles(this.createPortUsageConditionalNodeStyles().toArray(ConditionalNodeStyle[]::new))
                .build();
    }

    @Override
    public void link(DiagramDescription diagramDescription, IViewDiagramElementFinder cache) {
        cache.getNodeDescription(NODE_DESCRIPTION_NAME).ifPresent(nodeDescription -> {
            var paletteProvider = new FunctionPortPaletteProvider();
            nodeDescription.setPalette(paletteProvider.createNodePalette());
            nodeDescription.getEdgeTools().addAll(this.edgeToolConverter.convertToEdgeToolsWithPalette(paletteProvider.createEdgeTools(cache)));
        });
    }

    private NodeStyleDescription createPortUnsetNodeStyle() {
        return this.diagramBuilderHelper.newRectangularNodeStyleDescription()
                .borderRadius(0)
                .background(this.colorProvider.getColor(SDFBViewConstants.FUNCTION_PORT_BACKGROUND_COLOR))
                .borderColor(this.colorProvider.getColor(SDFBViewConstants.FUNCTION_PORT_BORDER_COLOR))
                .build();
    }

    private List<ConditionalNodeStyle> createPortUsageConditionalNodeStyles() {
        var borderColor = this.colorProvider.getColor(ViewConstants.DEFAULT_BORDER_COLOR);
        return List.of(
                this.diagramBuilderHelper.newConditionalNodeStyle()
                        .condition(ServiceMethod.of0(CommonQueryService::isInFeature).aqlSelf())
                        .style(this.imageNodeStyleDescriptionProvider.createImageNodeStyleDescription(INPUT_ICON, borderColor, 0))
                        .build(),
                this.diagramBuilderHelper.newConditionalNodeStyle()
                        .condition(ServiceMethod.of0(CommonQueryService::isOutFeature).aqlSelf())
                        .style(this.imageNodeStyleDescriptionProvider.createImageNodeStyleDescription(OUTPUT_ICON, borderColor, 0))
                        .build());
    }
}
