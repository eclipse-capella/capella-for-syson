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

package org.eclipse.capella.diagram.sdfb.view;

import java.util.List;

import org.eclipse.capella.diagram.sdfb.view.edges.describes.DescribesEdgeDescriptionProvider;
import org.eclipse.capella.diagram.sdfb.view.edges.functionalexchange.FunctionalExchangeEdgeDescriptionProvider;
import org.eclipse.capella.diagram.sdfb.view.nodes.function.FunctionNodeDescriptionProvider;
import org.eclipse.capella.diagram.sdfb.view.nodes.function.FunctionPortNodeDescriptionProvider;
import org.eclipse.capella.diagram.sdfb.view.nodes.functionalchain.FunctionalChainNodeDescriptionProvider;
import org.eclipse.capella.diagram.sdfb.view.nodes.requirement.RequirementNodeDescriptionProvider;
import org.eclipse.capella.diagram.sdfb.view.nodes.requirement.compartment.SDFBCompartmentItemNodeDescriptionProvider;
import org.eclipse.capella.diagram.sdfb.view.nodes.requirement.compartment.SDFBCompartmentNodeDescriptionProvider;
import org.eclipse.capella.diagram.sdfb.view.services.SDFBDiagramService;
import org.eclipse.sirius.components.view.RepresentationDescription;
import org.eclipse.sirius.components.view.builder.DefaultViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.builder.providers.IDiagramElementDescriptionProvider;
import org.eclipse.sirius.components.view.builder.providers.IRepresentationDescriptionProvider;
import org.eclipse.sirius.components.view.diagram.ArrangeLayoutDirection;
import org.eclipse.sirius.components.view.diagram.DiagramLayoutOption;
import org.eclipse.syson.sysml.SysmlPackage;
import org.eclipse.syson.util.ServiceMethod;
import org.eclipse.syson.util.SysMLMetamodelHelper;

/**
 * Describes the System Data Flow Blank diagram.
 *
 * @author vblainobeo
 */
public class SDFBViewDiagramDescriptionProvider implements IRepresentationDescriptionProvider {

    public static final String DESCRIPTION_NAME = "SDFB - System Data Flow Blank";

    private final DiagramBuilders diagramBuilderHelper = new DiagramBuilders();

    @Override
    public RepresentationDescription create(IColorProvider colorProvider) {
        var toolbar = this.diagramBuilderHelper.newDiagramToolbar()
                .expandedByDefault(true)
                .build();

        var diagramDescription = this.diagramBuilderHelper.newDiagramDescription()
                .arrangeLayoutDirection(ArrangeLayoutDirection.RIGHT)
                .layoutOption(DiagramLayoutOption.NONE)
                .domainType(SysMLMetamodelHelper.buildQualifiedName(SysmlPackage.eINSTANCE.getActionUsage()))
                .name(DESCRIPTION_NAME)
                .titleExpression(DESCRIPTION_NAME)
                .preconditionExpression(ServiceMethod.of0(SDFBDiagramService::canCreateSDFBDiagram).aqlSelf())
                .toolbar(toolbar)
                .style(this.diagramBuilderHelper.newDiagramStyleDescription().build())
                .build();

        var cache = new DefaultViewDiagramElementFinder();
        List<IDiagramElementDescriptionProvider> diagramElementDescriptionProviders = List.of(
                new FunctionalExchangeEdgeDescriptionProvider(colorProvider),
                new FunctionNodeDescriptionProvider(colorProvider),
                new FunctionPortNodeDescriptionProvider(colorProvider),
                new SDFBCompartmentItemNodeDescriptionProvider(SysmlPackage.eINSTANCE.getRequirementUsage(),
                        SysmlPackage.eINSTANCE.getElement_Documentation(), colorProvider),
                new SDFBCompartmentNodeDescriptionProvider(SysmlPackage.eINSTANCE.getRequirementUsage(),
                        SysmlPackage.eINSTANCE.getElement_Documentation(), colorProvider),
                new RequirementNodeDescriptionProvider(colorProvider),
                new DescribesEdgeDescriptionProvider(colorProvider),
                new FunctionalChainNodeDescriptionProvider(colorProvider)
        );
        diagramElementDescriptionProviders.stream().map(IDiagramElementDescriptionProvider::create).forEach(cache::put);
        diagramElementDescriptionProviders.forEach(provider -> provider.link(diagramDescription, cache));
        diagramDescription.setPalette(new SDFBDiagramPaletteProvider().createDiagramPalette(cache));
        var groupPalette = new SDFBGroupPaletteProvider().createGroupPalette(cache);
        diagramDescription.setGroupPalette(groupPalette);

        return diagramDescription;
    }
}
