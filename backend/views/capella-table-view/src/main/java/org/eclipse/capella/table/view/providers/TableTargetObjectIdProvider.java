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
package org.eclipse.capella.table.view.providers;

import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.sirius.components.representations.RepresentationVariables;
import org.eclipse.sirius.components.representations.VariableManager;

import java.util.Objects;
import java.util.function.Function;

/**
 * Used to compute the targetObjectIds for function table elements.
 *
 * @author ntinsalhi
 */
public class TableTargetObjectIdProvider implements Function<VariableManager, String> {

    private final IIdentityService identityService;

    public TableTargetObjectIdProvider(IIdentityService identityService) {
        this.identityService = Objects.requireNonNull(identityService);
    }

    @Override
    public String apply(VariableManager variableManager) {
        return variableManager.get(RepresentationVariables.SELF.name(), Object.class)
                .map(this.identityService::getId)
                .orElse(null);
    }
}
