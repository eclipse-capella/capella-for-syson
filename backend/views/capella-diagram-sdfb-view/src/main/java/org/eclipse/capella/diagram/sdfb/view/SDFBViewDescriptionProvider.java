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

import org.eclipse.capella.common.view.diagram.services.api.IDiagramViewDescriptionProvider;
import org.eclipse.sirius.components.view.FixedColor;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.ViewFactory;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.builder.providers.IRepresentationDescriptionProvider;
import org.eclipse.syson.services.ColorProvider;
import org.springframework.stereotype.Service;

/**
 * Registers the System Data Flow Blank diagram in the application.
 *
 * @author vblainobeo
 */
@Service
public class SDFBViewDescriptionProvider implements IDiagramViewDescriptionProvider {

    private static final String BLACK_COLOR = "#000000";

    @Override
    public String getViewDiagramId() {
        return "SystemDataFlowBlank";
    }

    @Override
    public IRepresentationDescriptionProvider getRepresentationDescriptionProvider() {
        return new SDFBViewDiagramDescriptionProvider();
    }

    @Override
    public IColorProvider getColorProvider(View view) {
        var colorPalette = ViewFactory.eINSTANCE.createColorPalette();
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.FUNCTION_BACKGROUND_COLOR, "#CBE5AC"));
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.FUNCTION_BORDER_COLOR, "#046866"));
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.FUNCTION_LABEL_COLOR, "#046866"));
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.FUNCTION_PORT_BACKGROUND_COLOR, "#FFFFFF"));
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.FUNCTION_PORT_BORDER_COLOR, "#1C2A3F"));
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.FUNCTIONAL_EXCHANGE_BACKGROUND_COLOR, "#325C14"));
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.REQUIREMENT_BACKGROUND_COLOR, "#D8C3D6"));
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.REQUIREMENT_BORDER_COLOR, "#72496E"));
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.REQUIREMENT_LABEL_COLOR, "#72496E"));
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.DESCRIBES_BACKGROUND_COLOR, "#72496E"));
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.FUNCTIONAL_CHAIN_BACKGROUND_COLOR_0, "#FF2F1A"));
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.FUNCTIONAL_CHAIN_BACKGROUND_COLOR_1, "#079459"));
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.FUNCTIONAL_CHAIN_BACKGROUND_COLOR_2, "#01C1FF"));
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.FUNCTIONAL_CHAIN_BORDER_COLOR, "#18340E"));
        colorPalette.getColors().add(this.createColor(SDFBViewConstants.FUNCTIONAL_CHAIN_LABEL_COLOR, BLACK_COLOR));
        view.getColorPalettes().add(colorPalette);
        return new ColorProvider(view);
    }

    private FixedColor createColor(String name, String value) {
        var color = ViewFactory.eINSTANCE.createFixedColor();
        color.setName(name);
        color.setValue(value);
        return color;
    }
}
