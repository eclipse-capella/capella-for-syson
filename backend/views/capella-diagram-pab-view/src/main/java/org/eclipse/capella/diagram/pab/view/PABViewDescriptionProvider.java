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

import org.eclipse.capella.common.view.diagram.services.api.IDiagramViewDescriptionProvider;
import org.eclipse.sirius.components.view.ColorPalette;
import org.eclipse.sirius.components.view.FixedColor;
import org.eclipse.sirius.components.view.View;
import org.eclipse.sirius.components.view.ViewFactory;
import org.eclipse.sirius.components.view.builder.providers.IColorProvider;
import org.eclipse.sirius.components.view.builder.providers.IRepresentationDescriptionProvider;
import org.eclipse.syson.services.ColorProvider;
import org.springframework.stereotype.Service;

/**
 * Registers the Physical Architecture Blank diagram in the application.
 *
 * @author tbezierslafosse
 */
@Service
public class PABViewDescriptionProvider implements IDiagramViewDescriptionProvider {

    @Override
    public String getViewDiagramId() {
        return PABViewConstants.DIAGRAM_ID;
    }

    @Override
    public IRepresentationDescriptionProvider getRepresentationDescriptionProvider() {
        return new PABViewDiagramDescriptionProvider();
    }

    @Override
    public IColorProvider getColorProvider(View view) {
        IColorProvider colorProvider = new ColorProvider(view);
        view.getColorPalettes().add(this.createColorPalette());
        return colorProvider;
    }

    private ColorPalette createColorPalette() {
        var palette = ViewFactory.eINSTANCE.createColorPalette();
        palette.getColors().add(this.createFixedColor(PABViewConstants.COMPONENT_BACKGROUND_COLOR, "#ffffdc"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.COMPONENT_BORDER_COLOR, "#7b694f"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.COMPONENT_LABEL_COLOR, "#000000"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.SYSTEM_BACKGROUND_COLOR, "#eaeaea"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.SYSTEM_BORDER_COLOR, "#808080"));
        palette.getColors().add(this.createFixedColor("ACTOR_BACKGROUND_COLOR", "#dafdff"));
        palette.getColors().add(this.createFixedColor("ACTOR_BORDER_COLOR", "#4a4a97"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.BEHAVIOR_BACKGROUND_COLOR, "#c3e6ff"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.BEHAVIOR_BORDER_COLOR, "#4a4a97"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.FUNCTION_BACKGROUND_COLOR, "#c5ffa6"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.FUNCTION_BORDER_COLOR, "#095c2e"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.FUNCTION_LABEL_COLOR, "#095c2e"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.COMPONENT_PORT_BACKGROUND_COLOR, "#FFFFFF"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.COMPONENT_PORT_BORDER_COLOR, "#1C2A3F"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.PHYSICAL_PORT_BACKGROUND_COLOR, "#ffff80"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.PHYSICAL_LINK_COLOR, "#ef2929"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.REQUIREMENT_BACKGROUND_COLOR, "#d8c3d6"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.REQUIREMENT_BORDER_COLOR, "#72496e"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.REQUIREMENT_LABEL_COLOR, "#72496e"));
        palette.getColors().add(this.createFixedColor(PABViewConstants.DESCRIBES_BACKGROUND_COLOR, "#72496E"));
        return palette;
    }

    private FixedColor createFixedColor(String name, String value) {
        var color = ViewFactory.eINSTANCE.createFixedColor();
        color.setName(name);
        color.setValue(value);
        return color;
    }
}
