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
package org.eclipse.capella.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

/**
 * Constants shared across multiple tests.
 *
 * @author gdaniel
 */
public final class ArchitectureConstants {

    public static final String CAPELLA_APPLICATION = "org.eclipse.capella..";

    public static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(location -> location.contains("/capella-application/"))
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_JARS)
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(CAPELLA_APPLICATION);

    public static final JavaClasses TEST_CLASSES = new ClassFileImporter()
            .withImportOption(location -> location.contains("/capella-application/"))
            .withImportOption(ImportOption.Predefined.ONLY_INCLUDE_TESTS)
            .importPackages(CAPELLA_APPLICATION);

    private ArchitectureConstants() {
        // Prevent instantiation
    }
}
