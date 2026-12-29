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
package org.eclipse.capella.common.view.diagram.services.api;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.eclipse.sirius.components.collaborative.diagrams.DiagramContext;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.diagrams.Node;
import org.eclipse.sirius.components.diagrams.description.NodeDescription;
import org.eclipse.syson.sysml.Element;

/**
 * Manipulates diagram views without changing their semantic elements.
 *
 * @author gdaniel
 */
public interface IDiagramViewService {

    /**
     * Resolves the compatible rendered parent to display the provided {@code element}.
     * <p>
     * This method returns the <i>nearest</i> compatible parent when multiple locations are available to display {@code element}. For example, given a hierarchy of components {@code c1 > c2 > c3},
     * when resolving the parent of {@code c3}, the method will return {@code c2} if it is visible, or {@code c1} of {@code c2} is not visible.
     * <p>
     * This method returns the diagram if there is no node that can display {@code element}, and if the diagram can display it. In the example below, the computed parent view for {@code c3} would be
     * the diagram if {@code c1} and {@code c2} are not displayed.
     *
     * @param element
     *         the semantic element to display
     * @param editingContext
     *         the current editing context
     * @param diagramContext
     *         the current diagram context
     * @param convertedNodes
     *         the complete map of converted node descriptions for the diagram
     * @return the compatible {@link Node} or {@link org.eclipse.sirius.components.diagrams.Diagram}, if any
     */
    Optional<Object> resolveParentView(Element element, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes);

    /**
     * Creates or reuses a view at the supplied graphical destination and relocates its already displayed children.
     * <p>
     * Capella for SysON services that create graphical elements are expected to use this class instead of SysON's implementation, since it provide additional relocation logic that doesn't exist in
     * SysON.
     *
     * @param element
     *         the semantic element to display
     * @param graphicalParent
     *         the destination {@link Node}, {@link org.eclipse.sirius.components.diagrams.Diagram}, or child-node {@link org.eclipse.sirius.components.diagrams.ViewCreationRequest}
     * @param editingContext
     *         the current editing context
     * @param diagramContext
     *         the current diagram context
     * @param convertedNodes
     *         the complete map of converted node descriptions for the diagram
     * @return the existing {@link Node} or new {@link org.eclipse.sirius.components.diagrams.ViewCreationRequest}, or empty when no view can be created
     */
    Optional<Object> createView(Element element, Object graphicalParent, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes);

    /**
     * Moves the supplied node and its displayed subtree to an explicit graphical destination.
     *
     * @param element
     *         the semantic element represented by the source node
     * @param sourceNode
     *         the existing node to move
     * @param targetView
     *         the destination {@link Node}, {@link org.eclipse.sirius.components.diagrams.Diagram}, or  {@link org.eclipse.sirius.components.diagrams.ViewCreationRequest}
     * @param editingContext
     *         the current editing context
     * @param diagramContext
     *         the current diagram context
     * @param convertedNodes
     *         the converted node descriptions
     * @return {@code true} if the node was moved to the target, {@code false} otherwise.
     */
    boolean moveView(Element element, Node sourceNode, Object targetView, IEditingContext editingContext, DiagramContext diagramContext,
            Map<org.eclipse.sirius.components.view.diagram.NodeDescription, NodeDescription> convertedNodes);

    /**
     * Finds a view matching {@code element} if it exists.
     * <p>
     * This method returns either a queued {@link org.eclipse.sirius.components.diagrams.ViewCreationRequest} matching the element (which can be used to create several views at once), or an existing
     * {@link Node} that isn't scheduled for deletion.
     *
     * @param element
     *         the semantic element represented by the view
     * @param diagramContext
     *         the current diagram context
     * @return the pending creation request or existing node, if any
     */
    Optional<Object> findView(Element element, DiagramContext diagramContext);

    /**
     * Resolves the identifier of the provided {@code view}.
     * <p>
     * The resolved identifier is either the identifier of the {@link Node} or {@link org.eclipse.sirius.components.diagrams.Diagram}, or the identifier of the {@link Node} that will be created by the
     * provided {@link org.eclipse.sirius.components.diagrams.ViewCreationRequest}. This means that the result of this method can be used seamlessly as the identifier of the parent of a
     * {@link org.eclipse.sirius.components.diagrams.ViewCreationRequest} (e.g. to create nested views).
     *
     * @param view
     *         the {@link Node}, {@link org.eclipse.sirius.components.diagrams.Diagram}, or {@link org.eclipse.sirius.components.diagrams.ViewCreationRequest}
     * @param diagramContext
     *         the current diagram context
     * @return the existing or future view identifier
     */
    String getViewId(Object view, DiagramContext diagramContext);

    void addRecursiveViewCreationRequestsForSubtree(Node sourceNode, String newParentElementId, DiagramContext diagramContext, Set<String> alreadyCreatedNodeIds);
}
