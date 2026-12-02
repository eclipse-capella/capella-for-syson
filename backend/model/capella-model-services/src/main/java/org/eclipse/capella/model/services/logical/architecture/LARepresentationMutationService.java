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
 *     DB Netz AG - implementation
 *******************************************************************************/
package org.eclipse.capella.model.services.logical.architecture;

import org.eclipse.syson.sysml.Annotation;
import org.eclipse.syson.sysml.Comment;
import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.SysmlFactory;
import org.eclipse.syson.sysml.metamodel.services.ElementInitializerSwitch;
import org.eclipse.syson.sysml.metamodel.services.MetamodelMutationElementService;


/**
 * Logical Architecture (LA) related mutation service. This class only concerns representation related services, it may depend on other beans or the editingContext.
 *
 * @author frouene
 */
public class LARepresentationMutationService {

    private final ElementInitializerSwitch elementInitializerSwitch;

    private final MetamodelMutationElementService metamodelMutationElementService;

    public LARepresentationMutationService() {
        this.elementInitializerSwitch = new ElementInitializerSwitch();
        this.metamodelMutationElementService = new MetamodelMutationElementService();
    }

    public Comment createComment(Element parent) {
        Comment comment = SysmlFactory.eINSTANCE.createComment();
        comment.setBody("New comment");
        this.metamodelMutationElementService.addChildInParent(parent, comment);
        this.elementInitializerSwitch.doSwitch(comment);
        return comment;
    }

    /**
     * Creates an Annotation linking a Comment to an Element it annotates.
     * @param comment the Comment (source)
     * @param target the Element being annotated (target)
     * @return the created Annotation
     */
    public Annotation createCommentLink(Comment comment, Element target) {
        Annotation annotation = SysmlFactory.eINSTANCE.createAnnotation();
        annotation.setAnnotatedElement(target);
        comment.getOwnedRelationship().add(annotation);
        return annotation;
    }
}
