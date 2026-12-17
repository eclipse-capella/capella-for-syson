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

import org.eclipse.capella.model.transverse.services.CommonCreationService;
import org.eclipse.sirius.components.view.builder.generated.diagram.DiagramBuilders;
import org.eclipse.sirius.components.view.builder.generated.view.ViewBuilders;
import org.eclipse.sirius.components.view.diagram.NodeTool;
import org.eclipse.syson.util.ServiceMethod;

/**
 * Provides function port creation tools in SDFB.
 *
 * @author vblainobeo
 */
public class FunctionPortToolProvider {

    protected final ViewBuilders viewBuilderHelper;

    private final DiagramBuilders diagramBuilderHelper;

    public FunctionPortToolProvider() {
        this.viewBuilderHelper = new ViewBuilders();
        this.diagramBuilderHelper = new DiagramBuilders();
    }

    public NodeTool createNewInputFunctionPortNodeTool() {
        return this.createFunctionPortTool("New Input Function Port", "/icons/full/obj16/FunctionInputPort.svg",
                ServiceMethod.of1(CommonCreationService::createFunctionPort).aqlSelf("sysml::FeatureDirectionKind::_in"));
    }

    public NodeTool createNewOutputFunctionPortNodeTool() {
        return this.createFunctionPortTool("New Output Function Port", "/icons/full/obj16/FunctionOutputPort.svg",
                ServiceMethod.of1(CommonCreationService::createFunctionPort).aqlSelf("sysml::FeatureDirectionKind::_out"));
    }

    private NodeTool createFunctionPortTool(String name, String icon, String expression) {
        return this.diagramBuilderHelper.newNodeTool()
                .elementsToSelectExpression("aql:newElement")
                .name(name)
                .iconURLsExpression(icon)
                .body(this.viewBuilderHelper.newLet()
                        .variableName("newElement")
                        .valueExpression(expression)
                        .children(this.viewBuilderHelper.newChangeContext()
                            .expression("aql:newElement")
                            .build())
                        .build())
                .build();
    }
}
