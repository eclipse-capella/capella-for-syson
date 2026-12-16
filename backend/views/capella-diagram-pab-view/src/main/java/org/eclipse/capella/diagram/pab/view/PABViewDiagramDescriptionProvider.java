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

import org.eclipse.capella.diagram.pab.view.nodes.component.PhysicalComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.componentport.ComponentPortNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.behavior.DeployedBehaviorComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.behavior.BehaviorComponentNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.services.PABDiagramService;
import org.eclipse.capella.diagram.pab.view.nodes.function.FunctionNodeDescriptionProvider;
import org.eclipse.capella.diagram.pab.view.nodes.function.FunctionPortNodeDescriptionProvider;
import org.eclipse.sirius.components.view.RepresentationDescription;
import org.eclipse.sirius.components.view.builder.DefaultViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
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
        var componentProvider = new PhysicalComponentNodeDescriptionProvider(colorProvider);
        var behaviorProvider = new BehaviorComponentNodeDescriptionProvider(colorProvider);
        var deployedProvider = new DeployedBehaviorComponentNodeDescriptionProvider(colorProvider);
        var functionProvider = new FunctionNodeDescriptionProvider(colorProvider);
        var functionPortProvider = new FunctionPortNodeDescriptionProvider(colorProvider);
        var componentPortProvider = new ComponentPortNodeDescriptionProvider(colorProvider);
        cache.put(componentPortProvider.create());
        cache.put(functionPortProvider.create());
        cache.put(functionProvider.create());
        cache.put(componentProvider.create());
        cache.put(behaviorProvider.create());
        cache.put(deployedProvider.create());
        componentProvider.link(diagramDescription, cache);
        behaviorProvider.link(diagramDescription, cache);
        deployedProvider.link(diagramDescription, cache);
        functionProvider.link(diagramDescription, cache);
        functionPortProvider.link(diagramDescription, cache);
        componentPortProvider.link(diagramDescription, cache);
        diagramDescription.setPalette(new PABDiagramPaletteProvider().createDiagramPalette(cache));
        return diagramDescription;
    }
}
