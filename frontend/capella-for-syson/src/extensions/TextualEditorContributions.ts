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

/*
 * Temporarily retrieve textual editor contributions from SysON's exported registry because the editor components
 * are not exported individually.
 * Remove this entire file once SysON #2777 is fixed.
 */

import { representationFactoryExtensionPoint } from '@eclipse-sirius/sirius-components-core';
import {
  paletteToolExtensionPoint,
  paletteToolOverrideExtensionPoint,
} from '@eclipse-sirius/sirius-components-palette';
import {
  GQLTreeItemContextMenuEntry,
  TREE_REPRESENTATION_KIND,
  treeItemContextMenuEntryOverrideExtensionPoint,
} from '@eclipse-sirius/sirius-components-trees';
import { sysONExtensionRegistry } from '@eclipse-syson/syson-components';

const openTextualEditorTool: GQLTreeItemContextMenuEntry = {
  id: 'openTextualEditor',
  label: 'Open in Textual Editor',
  iconURL: [],
  keyBindings: [],
  __typename: 'SingleClickTreeItemTool',
};

export const textualEditorRepresentationFactories =
  sysONExtensionRegistry.getData(representationFactoryExtensionPoint)?.data ?? [];

export const textualEditorPaletteTools =
  sysONExtensionRegistry.getData(paletteToolExtensionPoint)?.data.filter((contribution) => {
    return contribution.id === 'showInTextualEditor';
  }) ?? [];

export const textualEditorPaletteOverrides =
  sysONExtensionRegistry.getData(paletteToolOverrideExtensionPoint)?.data.filter((contribution) => {
    return contribution.canHandle(TREE_REPRESENTATION_KIND, openTextualEditorTool);
  }) ?? [];

export const textualEditorContextMenuOverrides =
  sysONExtensionRegistry.getData(treeItemContextMenuEntryOverrideExtensionPoint)?.data.filter((contribution) => {
    return contribution.canHandle(openTextualEditorTool);
  }) ?? [];
