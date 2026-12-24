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

package org.eclipse.capella.diagram.pab.view;

import java.util.List;

import org.eclipse.capella.diagram.pab.view.edges.componentexchange.ComponentExchangeEdgeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.edges.describes.DescribesEdgeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.edges.physicallink.PhysicalLinkEdgeDescriptionProvider;

import org.eclipse.capella.diagram.pab.view.nodes.component.PhysicalComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.edges.functionalexchange.FunctionalExchangeEdgeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.componentport.ComponentPortNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.behavior.DeployedBehaviorComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.behavior.BehaviorComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.services.PABDiagramService;
import org.eclipse.capella.diagram.pab.view.nodes.function.FunctionNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.function.FunctionPortNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.system.PhysicalSystemNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.requirement.RequirementNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.requirement.compartment.PABCompartmentItemNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.requirement.compartment.PABCompartmentNodeDescriptionProvider;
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
 * Describe the Physical Architecture Blank diagram.
 *
 * @author tbezierslafosse
 */
public class PABViewDiagramDescriptionProvider implements IRepresentationDescriptionProvider {

    public static final String DESCRIPTION_NAME = PABViewConstants.DESCRIPTION_NAME;

    private final DiagramBuilders diagramBuilderHelper = new DiagramBuilders();

    @Override
    public RepresentationDescription create(IColorProvider colorProvider) {
        var toolbar = this.diagramBuilderHelper.newDiagramToolbar()
                .expandedByDefault(true)
                .build();

        var diagramDescription = this.diagramBuilderHelper.newDiagramDescription()
                .arrangeLayoutDirection(ArrangeLayoutDirection.RIGHT)
                .layoutOption(DiagramLayoutOption.NONE)
                .domainType(SysMLMetamodelHelper.buildQualifiedName(SysmlPackage.eINSTANCE.getNamespace()))
                .name(DESCRIPTION_NAME)
                .titleExpression(DESCRIPTION_NAME)
                .preconditionExpression(ServiceMethod.of0(PABDiagramService::canCreatePABDiagram).aqlSelf())
                .toolbar(toolbar)
                .groupPalette(new PABGroupPaletteProvider().createGroupPalette())
                .style(this.diagramBuilderHelper.newDiagramStyleDescription().build())
                .build();

        var cache = new DefaultViewDiagramElementFinder();
        List<IDiagramElementDescriptionProvider> diagramElementDescriptionProviders = List.of(
                new PhysicalComponentNodeDescriptionProvider(colorProvider),
                new PhysicalSystemNodeDescriptionProvider(colorProvider),
                new BehaviorComponentNodeDescriptionProvider(colorProvider),
                new DeployedBehaviorComponentNodeDescriptionProvider(colorProvider),
                new FunctionNodeDescriptionProvider(colorProvider),
                new FunctionPortNodeDescriptionProvider(colorProvider),
                new ComponentPortNodeDescriptionProvider(colorProvider),
                new PABCompartmentItemNodeDescriptionProvider(SysmlPackage.eINSTANCE.getRequirementUsage(),
                        SysmlPackage.eINSTANCE.getElement_Documentation(), colorProvider),
                new PABCompartmentNodeDescriptionProvider(SysmlPackage.eINSTANCE.getRequirementUsage(),
                        SysmlPackage.eINSTANCE.getElement_Documentation(), colorProvider),
                new RequirementNodeDescriptionProvider(colorProvider),
                new FunctionalExchangeEdgeDescriptionProvider(colorProvider),
                new ComponentExchangeEdgeDescriptionProvider(colorProvider),
                new PhysicalLinkEdgeDescriptionProvider(colorProvider),
                new DescribesEdgeDescriptionProvider(colorProvider)
        );

        diagramElementDescriptionProviders.stream().map(IDiagramElementDescriptionProvider::create).forEach(cache::put);
        diagramElementDescriptionProviders.forEach(diagramElementDescriptionProvider -> diagramElementDescriptionProvider.link(diagramDescription, cache));

        diagramDescription.setPalette(new PABDiagramPaletteProvider().createDiagramPalette(cache));
        return diagramDescription;
    }
}
