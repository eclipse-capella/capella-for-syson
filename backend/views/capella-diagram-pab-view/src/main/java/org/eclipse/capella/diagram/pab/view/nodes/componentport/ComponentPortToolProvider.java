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
package org.eclipse.capella.diagram.pab.view.nodes.componentport;

import org.eclipse.capella.model.services.physical.architecture.PAMutationService;
import org.eclipse.capella.model.services.physical.architecture.PAQueryService;
import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.capella.model.transverse.services.CommonQueryService;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.view.builder.IViewDiagramElementFinder;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ChangeContextBuilder;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.NodeContainmentKind;
import org.eclipse.sirius.components.view.diagram.NodeTool;
import org.eclipse.syson.util.AQLConstants;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Tools to create PAB component ports.
 *
 * @author tbezierslafosse
 */
public class ComponentPortToolProvider {

    protected final ViewBuilders viewBuilderHelper;

    private final DiagramBuilders diagramBuilderHelper;

    public ComponentPortToolProvider() {
        this.viewBuilderHelper = new ViewBuilders();
        this.diagramBuilderHelper = new DiagramBuilders();
    }

    public NodeTool createNewPhysicalPortNodeTool(IViewDiagramElementFinder cache) {
        var tool = this.createComponentPortTool(cache, "Physical Ports", "/icons/full/obj16/PhysicalPort.svg",
                ServiceMethod.of0(PAMutationService::createPhysicalPortPA).aqlSelf());
        tool.setPreconditionExpression(ServiceMethod.of0(PAQueryService::canCreatePhysicalPort).aqlSelf());
        return tool;
    }

    public NodeTool createNewInputComponentPortNodeTool(IViewDiagramElementFinder cache) {
        return this.createComponentPortTool(cache, "New Input Port", "/icons/full/obj16/InFlowPort.svg",
                ServiceMethod.of1(CommonCreationService::createComponentPort).aqlSelf("sysml::FeatureDirectionKind::_in"));
    }

    public NodeTool createNewOutputComponentPortNodeTool(IViewDiagramElementFinder cache) {
        return this.createComponentPortTool(cache, "New Output Port", "/icons/full/obj16/OutFlowPort.svg",
                ServiceMethod.of1(CommonCreationService::createComponentPort).aqlSelf("sysml::FeatureDirectionKind::out"));
    }

    public NodeTool createNewInOutComponentPortNodeTool(IViewDiagramElementFinder cache) {
        return this.createComponentPortTool(cache, "New InOut Port", "/icons/full/obj16/InOutFlowPort.svg",
                ServiceMethod.of1(CommonCreationService::createComponentPort).aqlSelf("sysml::FeatureDirectionKind::inout"));
    }

    private NodeTool createComponentPortTool(IViewDiagramElementFinder cache, String name, String icon, String expression) {
        var nodeToolBuilder = this.diagramBuilderHelper.newNodeTool()
                .preconditionExpression(ServiceMethod.of0(CommonQueryService::isBehaviorComponent).aqlSelf()
                        + " or self." + ServiceMethod.of0(PAQueryService::isNodePhysicalActor).name() + "()")
                .elementsToSelectExpression("aql:newElement").name(name).iconURLsExpression(icon);
        cache.getNodeDescription(ComponentPortNodeDescriptionProvider.NODE_DESCRIPTION_NAME).ifPresent(nodeDescription -> {
            ChangeContextBuilder changeContextBuilder = this.viewBuilderHelper.newChangeContext()
                    .expression("aql:newElement")
                    .children(this.diagramBuilderHelper.newCreateView()
                            .containmentKind(NodeContainmentKind.BORDER_NODE)
                            .elementDescription(nodeDescription)
                            .parentViewExpression("aql:selectedNode")
                            .semanticElementExpression(AQLConstants.AQL_SELF)
                            .variableName(Node.SELECTED_NODE)
                            .build());
            nodeToolBuilder.body(this.viewBuilderHelper.newLet()
                    .variableName("newElement")
                    .valueExpression(expression)
                    .children(changeContextBuilder.build())
                    .build());
        });
        return nodeToolBuilder.build();
    }
}
