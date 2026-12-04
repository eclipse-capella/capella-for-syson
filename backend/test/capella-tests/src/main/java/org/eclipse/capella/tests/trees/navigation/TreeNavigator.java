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

package org.eclipse.capella.tests.trees.navigation;

import java.util.List;
import java.util.stream.Stream;

import org.eclipse.sirius.components.trees.Tree;
import org.eclipse.sirius.components.trees.TreeItem;

/**
 * Eases the navigation of trees in tests.
 *
 * @author gdaniel
 */
public class TreeNavigator {

    private final Tree tree;

    public TreeNavigator(Tree tree) {
        this.tree = tree;
    }

    /**
     * Returns all the tree items from the tree.
     * <p>
     * Note that this method only shows items that are effectively visible in the current tree: it does not return items that are under a non-expanded parent.
     *
     * @return all the {@link TreeItem}s of the tree
     */
    public List<TreeItem> getAllTreeItems() {
        return this.tree.getChildren().stream()
                .flatMap(this::getTreeItems)
                .toList();
    }

    private Stream<TreeItem> getTreeItems(TreeItem treeItem) {
        return Stream.concat(Stream.of(treeItem), treeItem.getChildren().stream().flatMap(this::getTreeItems));
    }

}
