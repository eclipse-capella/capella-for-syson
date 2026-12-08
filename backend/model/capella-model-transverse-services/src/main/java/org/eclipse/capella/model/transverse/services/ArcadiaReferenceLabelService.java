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

package org.eclipse.capella.model.transverse.services;

import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_ALLOCATED_EXCHANGE_ITEMS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_ALLOCATED_FUNCTIONAL_EXCHANGES;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_ALLOCATED_FUNCTIONS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_ALLOCATED_FUNCTION_PORTS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_EXCHANGED_ITEMS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_INVOLVED_FUNCTIONAL_EXCHANGES;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_INVOLVED_FUNCTIONS;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_REALIZED;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_REALIZING;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_SOURCE;
import static org.eclipse.capella.model.transverse.services.CommonQueryService.ARCADIA_TARGET;

import java.util.Optional;

import org.eclipse.syson.sysml.Element;
import org.eclipse.syson.sysml.FeatureDirectionKind;
import org.eclipse.syson.sysml.Usage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Provides labels for arcadia references.
 *
 * @author gdaniel
 */
public class ArcadiaReferenceLabelService {

    private final Logger logger = LoggerFactory.getLogger(ArcadiaReferenceLabelService.class);

    private final CommonQueryService commonQueryService;

    private final ArcadiaElementNameService arcadiaElementNameService;

    public ArcadiaReferenceLabelService() {
        this.commonQueryService = new CommonQueryService();
        this.arcadiaElementNameService = new ArcadiaElementNameService();
    }

    public String getReferenceLabel(Element owner, String reference) {
        String result = "";
        Optional<ArcadiaEngineeringPerspective> optionalArcadiaEngineeringPerspective = this.commonQueryService.getArcadiaPerspective(owner);
        if (optionalArcadiaEngineeringPerspective.isPresent()) {
            ArcadiaEngineeringPerspective perspective = optionalArcadiaEngineeringPerspective.get();
            result = switch (reference) {
                case ARCADIA_INVOLVED_FUNCTIONAL_EXCHANGES -> this.getInvolvedFunctionalExchangesLabel(perspective);
                case ARCADIA_INVOLVED_FUNCTIONS -> this.getInvolvedFunctionsLabel(perspective);
                case ARCADIA_SOURCE -> this.getSourceFeatureLabel(owner, perspective);
                case ARCADIA_TARGET -> this.getTargetFeatureLabel(owner, perspective);
                case ARCADIA_ALLOCATED_FUNCTIONS -> this.getAllocatedFunctionsLabel(perspective);
                case ARCADIA_ALLOCATED_FUNCTION_PORTS -> "Allocated Function Ports";
                case ARCADIA_ALLOCATED_EXCHANGE_ITEMS -> "Allocated Exchange Items";
                case ARCADIA_ALLOCATED_FUNCTIONAL_EXCHANGES -> this.getAllocatedFunctionalExchangesLabel(perspective);
                case ARCADIA_EXCHANGED_ITEMS -> "Exchanged Items";
                case ARCADIA_REALIZED -> this.getRealizedLabel(owner);
                case ARCADIA_REALIZING -> this.getRealizingLabel(owner);
                default -> {
                    this.logger.atWarn()
                            .setMessage("Unknown reference {}")
                            .addArgument(reference)
                            .addKeyValue("reference", reference)
                            .addKeyValue("ownerId", Optional.of(owner).map(Element::getElementId).orElse(null))
                            .log();
                    yield "";
                }
            };
        } else {
            // This service shouldn't be called for elements that aren't in any perspective (e.g. SysML elements from a non-Capella SysML model).
            // Returns an empty string if it is called regardless.
            this.logger.atWarn()
                    .setMessage("Unknown perspective for owner {}")
                    .addArgument(owner.getElementId())
                    .addKeyValue("ownerId", Optional.of(owner).map(Element::getElementId).orElse(null))
                    .log();
        }
        return result;
    }

    private String getInvolvedFunctionalExchangesLabel(ArcadiaEngineeringPerspective perspective) {
        String result = "Involved Functional Exchanges";
        if (perspective == ArcadiaEngineeringPerspective.OperationalAnalysis) {
            result = "Involved Interactions";
        }
        return result;
    }

    private String getInvolvedFunctionsLabel(ArcadiaEngineeringPerspective perspective) {
        String result = "Involved Functions";
        if (perspective == ArcadiaEngineeringPerspective.OperationalAnalysis) {
            result = "Involved Operational Activities";
        }
        return result;
    }

    private String getSourceFeatureLabel(Element owner, ArcadiaEngineeringPerspective perspective) {
        // Source Feature should never be returned: this method should cover every exchange.
        String result = "Source Feature";
        if (this.commonQueryService.isFunctionalExchange(owner)) {
            result = "Source Function";
            if (perspective == ArcadiaEngineeringPerspective.OperationalAnalysis) {
                result = "Source Operational Activity";
            }
        } else if (this.commonQueryService.isComponentExchange(owner)) {
            result = "Source Port";
        }
        return result;
    }

    private String getTargetFeatureLabel(Element owner, ArcadiaEngineeringPerspective perspective) {
        // Target Feature should never be returned: this method should cover every exchange.
        String result = "Target Feature";
        if (this.commonQueryService.isFunctionalExchange(owner)) {
            result = "Target Function";
            if (perspective == ArcadiaEngineeringPerspective.OperationalAnalysis) {
                result = "Target Operational Activity";
            }
        } else if (this.commonQueryService.isComponentExchange(owner)) {
            result = "Target Port";
        }
        return result;
    }

    private String getAllocatedFunctionsLabel(ArcadiaEngineeringPerspective perspective) {
        String result = "Allocated Functions";
        if (perspective == ArcadiaEngineeringPerspective.OperationalAnalysis) {
            result = "Allocated Operational Activities";
        }
        return result;
    }

    private String getAllocatedFunctionalExchangesLabel(ArcadiaEngineeringPerspective perspective) {
        String result = "Allocated Functional Exchanges";
        if (perspective == ArcadiaEngineeringPerspective.OperationalAnalysis) {
            result = "Allocated Interactions";
        }
        return result;
    }

    private String getRealizedLabel(Element owner) {
        // @technical-debt: return an empty string to let callers know if owner can have a realized reference.
        // The existence of the reference should be extracted in a reusable service instead.
        String result = "";
        if (owner instanceof Usage usage) {
            result = this.commonQueryService.getArcadiaPerspective(usage)
                    .flatMap(ArcadiaEngineeringPerspective::getPreviousPerspective)
                    .flatMap(perspective -> this.arcadiaElementNameService.getElementName(usage, perspective))
                    .map(name -> "Realized " + this.getTraceabilityElementName(usage, name))
                    .orElse("");
        }
        return result;
    }

    private String getRealizingLabel(Element owner) {
        // @technical-debt: return an empty string to let callers know if owner can have a realizing reference.
        // The existence of the reference should be extracted in a reusable service instead.
        String result = "";
        if (owner instanceof Usage usage) {
            result = this.commonQueryService.getArcadiaPerspective(usage)
                    .flatMap(ArcadiaEngineeringPerspective::getNextPerspective)
                    .flatMap(perspective -> this.arcadiaElementNameService.getElementName(usage, perspective))
                    .map(name -> "Realizing " + this.getTraceabilityElementName(usage, name))
                    .orElse("");
        }
        return result;
    }

    private String getTraceabilityElementName(Usage usage, String name) {
        String result = this.getPluralName(name);
        if ("Function Port".equals(name)) {
            if (FeatureDirectionKind.IN == usage.getDirection()) {
                result = "Function Input Ports";
            } else if (FeatureDirectionKind.OUT == usage.getDirection()) {
                result = "Function Output Ports";
            }
        }
        return result;
    }

    private String getPluralName(String name) {
        String result = name + "s";
        if (name.endsWith("y")) {
            result = name.substring(0, name.length() - 1) + "ies";
        } else if (name.endsWith("s")) {
            result = name + "es";
        }
        return result;
    }
}
