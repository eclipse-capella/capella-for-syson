INSERT INTO semantic_data (
  id,
  created_on,
  last_modified_on
) VALUES (
  '416929fe-88f3-44a3-9a7b-649ac2e260f9',
  '2026-07-27 08:39:20.015891+00',
  '2026-07-27 08:39:20.015891+00'
);

INSERT INTO document (
  id,
  semantic_data_id,
  name,
  content,
  created_on,
  last_modified_on,
  is_read_only
) VALUES (
  '0fbf595a-7e8d-3814-a11b-12ba3223e7f7',
  '416929fe-88f3-44a3-9a7b-649ac2e260f9',
  'arcadia',
  $$
  {
    "json": {
      "version": "1.0",
      "encoding": "utf-8"
    },
    "ns": {
      "sysml": "http://www.eclipse.org/syson/sysml"
    },
    "content": [
      {
        "id": "35d2b0b3-d60a-4ed8-a8a5-348829b1bfab",
        "eClass": "sysml:Namespace",
        "data": {
          "eAnnotations": [
            {
              "source": "org.eclipse.syson.sysml.imported"
            }
          ],
          "elementId": "249b2400-2e79-4025-950d-1caad6d7908c",
          "ownedRelationship": [
            {
              "id": "1b4158e1-a7fc-4997-a991-af3061ddba5f",
              "eClass": "sysml:OwningMembership",
              "data": {
                "elementId": "c5d60e72-c195-4508-b2b8-541a329ba256",
                "ownedRelatedElement": [
                  {
                    "id": "846f1e84-5f8e-492f-9174-9390ce6e2193",
                    "eClass": "sysml:Comment",
                    "data": {
                      "elementId": "543f249e-b2a4-4f4a-90b5-36c880aae654",
                      "body": "* Copyright (c) 2026 OBEO\r\n * This program and the accompanying materials\r\n * are made available under the terms of the Eclipse Public License v2.0\r\n * which accompanies this distribution, and is available at\r\n * https://www.eclipse.org/legal/epl-2.0/\r\n *\r\n * SPDX-License-Identifier: EPL-2.0\r\n *\r\n * Contributors:\r\n *     Obeo and Thales Global Services - initial implementation"
                    }
                  }
                ]
              }
            },
            {
              "id": "a7111c32-9e48-4f8a-acfe-f39223966611",
              "eClass": "sysml:OwningMembership",
              "data": {
                "elementId": "8c4303f2-d5b5-4c44-b8a7-f043e9bcd094",
                "ownedRelatedElement": [
                  {
                    "id": "6ca535e2-9550-4f70-950c-7f2c84729e22",
                    "eClass": "sysml:LibraryPackage",
                    "data": {
                      "declaredName": "Arcadia",
                      "elementId": "f60f8fef-cbd2-4e1d-8fd4-48cedaadd6f7",
                      "ownedRelationship": [
                        {
                          "id": "78a6079d-24c3-4b49-b696-a53f3254b557",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "78a6079d-24c3-4b49-b696-a53f3254b557",
                            "ownedRelatedElement": [
                              {
                                "id": "b657f2e6-ae0e-4fe7-98a1-54d475583253",
                                "eClass": "sysml:Documentation",
                                "data": {
                                  "elementId": "b657f2e6-ae0e-4fe7-98a1-54d475583253",
                                  "body": "Version 0.1.0"
                                }
                              }
                            ],
                            "visibility": "private"
                          }
                        },
                        {
                          "id": "c6a60c4e-40d4-4d48-8284-691db9795a25",
                          "eClass": "sysml:MembershipImport",
                          "data": {
                            "elementId": "dc2ae36a-fa7c-4769-8537-f84f2bf1e6b5",
                            "importedMembership": "sysml:OwningMembership kermllibrary:///b2c6dd37-2084-3ce4-9ce2-580fdf30629c#770c6929-2eb2-5c03-aaff-570ce03a47b5"
                          }
                        },
                        {
                          "id": "b8e6480c-bfcc-4407-a184-13d5ec19bf96",
                          "eClass": "sysml:MembershipImport",
                          "data": {
                            "elementId": "414a68cf-f2a6-461e-91f4-6c204b763d48",
                            "importedMembership": "sysml:OwningMembership kermllibrary:///b2c6dd37-2084-3ce4-9ce2-580fdf30629c#f7bb3149-834c-5a36-bbed-335b2a37b3fe"
                          }
                        },
                        {
                          "id": "3c25d218-deb0-4849-923f-0321112a965e",
                          "eClass": "sysml:MembershipImport",
                          "data": {
                            "elementId": "b55fd88d-2488-482b-b0cc-9a6f7668bb4d",
                            "importedMembership": "sysml:OwningMembership kermllibrary:///e85548ea-3303-3b94-9a96-00f56f55c7e4#1dd62552-01ed-5164-8e92-92ea4c23f370"
                          }
                        },
                        {
                          "id": "aacbb8a7-7a5f-4db5-b55f-eaece7cac899",
                          "eClass": "sysml:NamespaceImport",
                          "data": {
                            "elementId": "aacbb8a7-7a5f-4db5-b55f-eaece7cac899",
                            "importedNamespace": "sysml:LibraryPackage sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#70bbca8b-7db0-513c-b32d-ff973a8da51e"
                          }
                        },
                        {
                          "id": "5666e923-519a-4cc7-8e40-f7f20bf72374",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "568c3b31-1c6b-44d9-9a4f-122963d70964",
                            "ownedRelatedElement": [
                              {
                                "id": "ac93c85b-3e7f-460c-8606-d15e278d0663",
                                "eClass": "sysml:OccurrenceDefinition",
                                "data": {
                                  "declaredName": "ArcadiaElement",
                                  "elementId": "c2db4436-d746-4733-8bed-3e15671c6c61",
                                  "ownedRelationship": [
                                    {
                                      "id": "54ababd0-db9a-410e-98a0-867ee0c1b123",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "54570a50-a587-4505-a4a3-8d9ebb7ab654",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "22226efc-51cc-405e-9390-f5869298b442",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "b0ed054d-1989-4e20-bafc-25204d817fc1",
                                              "body": "Reusable structure shared by all Arcadia elements."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    }
                                  ],
                                  "isAbstract": true
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "61ad2698-c35d-4587-a471-e0dc211843c4",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "4367c279-ffc9-4492-940e-f08e64562f9e",
                            "ownedRelatedElement": [
                              {
                                "id": "2786c37c-78cf-423e-876b-abe1e33e374b",
                                "eClass": "sysml:MetadataDefinition",
                                "data": {
                                  "declaredName": "ArcadiaPackage",
                                  "elementId": "37a6850e-bec4-483c-9e4c-dd46d8bb9e9c",
                                  "ownedRelationship": [
                                    {
                                      "id": "813784ea-6f20-40a8-bdea-fbb2adc9c469",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "659903b9-c0c7-4b74-9032-a117ad3dd416",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "02a1d310-d485-4a6c-95f4-bd6ae4f4b781",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "5fe3f936-6079-4e57-9af4-ff43d39e3a43",
                                              "body": "Used to annotate the top-level element of an Arcadia model and its engineering perspective packages (OA, SA, LA, PA, EPBS)"
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    },
                                    {
                                      "id": "414d43bb-9a08-4ceb-8739-44c81e685e51",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "414d43bb-9a08-4ceb-8739-44c81e685e51",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "9af043d7-872b-43c2-937b-a5ef995dd5b3",
                                            "eClass": "sysml:ReferenceUsage",
                                            "data": {
                                              "elementId": "9af043d7-872b-43c2-937b-a5ef995dd5b3",
                                              "ownedRelationship": [
                                                {
                                                  "id": "6c03852e-7e21-467d-a2cc-d8f360bc1cc0",
                                                  "eClass": "sysml:Subsetting",
                                                  "data": {
                                                    "elementId": "6c03852e-7e21-467d-a2cc-d8f360bc1cc0",
                                                    "subsettedFeature": "sysml:Feature kermllibrary:///eed035b6-25dc-32cd-8fdf-233aa595e17a#619988f5-49d9-5c7e-9785-f3edd5b4d3fd",
                                                    "subsettingFeature": "9af043d7-872b-43c2-937b-a5ef995dd5b3"
                                                  }
                                                },
                                                {
                                                  "id": "84dcfc57-ffe6-4668-a835-04ab9380ef5b",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "84dcfc57-ffe6-4668-a835-04ab9380ef5b",
                                                    "type": "sysml:Metaclass kermllibrary:///e85548ea-3303-3b94-9a96-00f56f55c7e4#24ff0d10-3e03-570b-a4d1-713e66a5c283",
                                                    "typedFeature": "9af043d7-872b-43c2-937b-a5ef995dd5b3"
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "c04540ff-41a9-486c-b303-82d64338f4f0",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "c04540ff-41a9-486c-b303-82d64338f4f0",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "42fc3106-db6e-476b-979b-464e3a0a0681",
                                            "eClass": "sysml:ReferenceUsage",
                                            "data": {
                                              "elementId": "42fc3106-db6e-476b-979b-464e3a0a0681",
                                              "ownedRelationship": [
                                                {
                                                  "id": "862edf8e-a855-4728-8aec-04fc65d6e063",
                                                  "eClass": "sysml:Subsetting",
                                                  "data": {
                                                    "elementId": "862edf8e-a855-4728-8aec-04fc65d6e063",
                                                    "subsettedFeature": "sysml:Feature kermllibrary:///eed035b6-25dc-32cd-8fdf-233aa595e17a#619988f5-49d9-5c7e-9785-f3edd5b4d3fd",
                                                    "subsettingFeature": "42fc3106-db6e-476b-979b-464e3a0a0681"
                                                  }
                                                },
                                                {
                                                  "id": "d67d9b3a-20ba-4f45-9a5b-0c8947d24c8b",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "d67d9b3a-20ba-4f45-9a5b-0c8947d24c8b",
                                                    "type": "sysml:MetadataDefinition sysmllibrary:///389615e8-f636-3405-928f-411d874ba837#3beb4da2-b801-51f5-ad6a-d353bd992f92",
                                                    "typedFeature": "42fc3106-db6e-476b-979b-464e3a0a0681"
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "0aef2815-b298-4133-b9c4-e85d55c4b785",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "d7c328c8-2396-4a2c-984f-9074a491e340",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "499f90ed-03a3-4095-b1c1-7f55b87444cc",
                                            "eClass": "sysml:EnumerationUsage",
                                            "data": {
                                              "declaredName": "engineeringPerspective",
                                              "elementId": "e69df7d5-61e8-4c22-8d6f-ac0442947b7c",
                                              "ownedRelationship": [
                                                {
                                                  "id": "eb8d80c6-3a6b-4378-918d-06a7f3f7e5d3",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "dea2f2f9-5a96-4b59-aa26-26e642fbfcca",
                                                    "type": "ac41c001-c15c-486b-a825-f18b422a5411",
                                                    "typedFeature": "499f90ed-03a3-4095-b1c1-7f55b87444cc"
                                                  }
                                                },
                                                {
                                                  "id": "966bbdea-f43e-4d0b-bb64-b97d93890122",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "966bbdea-f43e-4d0b-bb64-b97d93890122",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "db209dc0-301f-4709-b182-ebefc147573b",
                                                        "eClass": "sysml:Multiplicity",
                                                        "data": {
                                                          "elementId": "db209dc0-301f-4709-b182-ebefc147573b"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "2da5cb55-c6df-4818-baca-df6636bcf2d9",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "0724fec1-035c-4562-b09d-2ba424181f13",
                            "ownedRelatedElement": [
                              {
                                "id": "ac41c001-c15c-486b-a825-f18b422a5411",
                                "eClass": "sysml:EnumerationDefinition",
                                "data": {
                                  "declaredName": "ArcadiaEngineeringPerspective",
                                  "elementId": "70cc9fa3-3a67-4ab7-8b3c-ddc35c87a3a7",
                                  "ownedRelationship": [
                                    {
                                      "id": "9f6be016-ea7f-4c43-a7a0-85e9cdcd28b3",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "ba8f0d1b-1551-4cce-b054-1c7b718e12e7",
                                        "subclassifier": "ac41c001-c15c-486b-a825-f18b422a5411",
                                        "superclassifier": "sysml:DataType kermllibrary:///b2c6dd37-2084-3ce4-9ce2-580fdf30629c#76028d3d-69a4-5e12-9002-ce403e0244bd"
                                      }
                                    },
                                    {
                                      "id": "92811120-0037-4692-8a18-0378dbe8588f",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "83180ce8-8346-4bb5-ae1a-8ab8cf725f07",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "843e995e-2dcf-4d63-a970-f53d9b26fbc9",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "1425acd2-6bf3-4ab8-9082-199c857f5c5f",
                                              "body": "flag to indicate which engineering perspective you're in."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    },
                                    {
                                      "id": "6819c7d1-acd1-4a37-a595-db8fbf80c41c",
                                      "eClass": "sysml:VariantMembership",
                                      "data": {
                                        "elementId": "6d159bed-75a7-47d1-8b73-ae314928c3fa",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "b622efe4-7600-453f-9423-367d40ed1250",
                                            "eClass": "sysml:EnumerationUsage",
                                            "data": {
                                              "declaredName": "OperationalAnalysis",
                                              "elementId": "b7a146f6-6762-41c6-80ce-c273e9f4874b",
                                              "ownedRelationship": [
                                                {
                                                  "id": "f1973f76-d33c-4230-8a31-391282e0a465",
                                                  "eClass": "sysml:FeatureValue",
                                                  "data": {
                                                    "elementId": "2efd5a73-1cdc-4182-ad09-6ccdd4d679ed",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "acc75d08-4b0c-4182-b601-d53044a4bf82",
                                                        "eClass": "sysml:LiteralString",
                                                        "data": {
                                                          "elementId": "ebbf3dac-3ffa-4934-a8f4-d3da17c50f77",
                                                          "value": "Operational Analysis"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "906c397b-3583-49ec-8817-6e4781caa8be",
                                      "eClass": "sysml:VariantMembership",
                                      "data": {
                                        "elementId": "dffa5484-512c-4db3-b864-4739c4c95ce7",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "7ce0c94a-20f0-4837-bf73-a667ceb251cf",
                                            "eClass": "sysml:EnumerationUsage",
                                            "data": {
                                              "declaredName": "SystemAnalysis",
                                              "elementId": "ddef19be-3df8-4a32-b6e0-013b26a205c6",
                                              "ownedRelationship": [
                                                {
                                                  "id": "538d07fe-cac0-4cca-bc1f-91a32ebdc2d8",
                                                  "eClass": "sysml:FeatureValue",
                                                  "data": {
                                                    "elementId": "e7afe913-9246-42ad-ba32-a31998c6510b",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "70b0f43e-52f4-4613-8272-282c27833c12",
                                                        "eClass": "sysml:LiteralString",
                                                        "data": {
                                                          "elementId": "8d8f4c3c-a849-426a-9e32-beef3c403a80",
                                                          "value": "System Analysis"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "67a77d05-e5ba-4678-bed6-96d3acf5e42b",
                                      "eClass": "sysml:VariantMembership",
                                      "data": {
                                        "elementId": "dbb4a11f-b76d-45b3-8dd5-b522becd28d2",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "442305e6-bb20-447d-ba4e-a44e744939e3",
                                            "eClass": "sysml:EnumerationUsage",
                                            "data": {
                                              "declaredName": "LogicalArchitecture",
                                              "elementId": "f5cc11de-c442-44b6-bc09-d844f550f8b1",
                                              "ownedRelationship": [
                                                {
                                                  "id": "0500e59a-afa4-49ab-ae85-3a4a40eafac1",
                                                  "eClass": "sysml:FeatureValue",
                                                  "data": {
                                                    "elementId": "65437a70-308d-4092-a501-8cf8134870ea",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "1763d7db-5576-48ed-be25-6d2ed3e05b67",
                                                        "eClass": "sysml:LiteralString",
                                                        "data": {
                                                          "elementId": "d70b8b8b-6f13-4bf6-88fa-0c46d2136c5f",
                                                          "value": "Logical Architecture"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "73efed3a-4190-4743-8e39-1c8fe3894f88",
                                      "eClass": "sysml:VariantMembership",
                                      "data": {
                                        "elementId": "60452e01-4d6b-4d88-9b93-5363060e5659",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "07603c0c-0f1b-4964-927e-2918d3cedc40",
                                            "eClass": "sysml:EnumerationUsage",
                                            "data": {
                                              "declaredName": "PhysicalArchitecture",
                                              "elementId": "a5d768e2-68a4-4219-a01f-47e6bf050b26",
                                              "ownedRelationship": [
                                                {
                                                  "id": "e15f139f-b45b-450e-98f0-cc1d0ed679f4",
                                                  "eClass": "sysml:FeatureValue",
                                                  "data": {
                                                    "elementId": "0df5f14e-4ad7-4ba3-a7ea-6273d3b08810",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "f6b2b3ea-b41c-49fd-a87e-7449c243b9c8",
                                                        "eClass": "sysml:LiteralString",
                                                        "data": {
                                                          "elementId": "82019da6-2813-4433-af91-d99db1cbb8ea",
                                                          "value": "Physical Architecture"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "9c165bf5-a7bf-40c0-a75d-d9e158e7b7ca",
                                      "eClass": "sysml:VariantMembership",
                                      "data": {
                                        "elementId": "cbb7433a-397a-48e4-b45b-8d290ac59ca2",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "a4354e4f-ec3e-4d4e-b002-3634e976b45e",
                                            "eClass": "sysml:EnumerationUsage",
                                            "data": {
                                              "declaredName": "EPBS",
                                              "elementId": "650dc434-9b1f-4892-a83d-350b48303394",
                                              "ownedRelationship": [
                                                {
                                                  "id": "4f4fd24f-3d27-4bee-bd4d-aa8f58595af1",
                                                  "eClass": "sysml:FeatureValue",
                                                  "data": {
                                                    "elementId": "4f4fd24f-3d27-4bee-bd4d-aa8f58595af1",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "ea63c2b4-859d-4f5c-833b-d8bd82f88cad",
                                                        "eClass": "sysml:LiteralString",
                                                        "data": {
                                                          "elementId": "ea63c2b4-859d-4f5c-833b-d8bd82f88cad",
                                                          "value": "EPBS Architecture"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "883cb898-a545-4284-be6a-641996446a66",
                                      "eClass": "sysml:VariantMembership",
                                      "data": {
                                        "elementId": "0c7cfe0b-8578-47ad-8b58-86f472ebb541",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "333fb05e-f020-4a3c-993b-539404c57f5b",
                                            "eClass": "sysml:EnumerationUsage",
                                            "data": {
                                              "declaredName": "Generic",
                                              "elementId": "0c81a8de-a858-4667-b877-fb8bca027a17",
                                              "ownedRelationship": [
                                                {
                                                  "id": "8b41e936-ef82-4244-b7fc-bbc71f3da66f",
                                                  "eClass": "sysml:FeatureValue",
                                                  "data": {
                                                    "elementId": "7bcbec99-809d-4c62-98af-7d3f42b6c9db",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "7ca7a66e-d91f-40b6-84c8-65cc9371d15c",
                                                        "eClass": "sysml:LiteralString",
                                                        "data": {
                                                          "elementId": "8deff5c0-13f8-42ed-b462-c63a955ea645",
                                                          "value": "Generic"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "7ef1bb7e-503b-4785-b70f-d30528556a14",
                                      "eClass": "sysml:VariantMembership",
                                      "data": {
                                        "elementId": "e0b813dd-a815-4505-bac4-8b6c6c114a06",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "744d6a53-7fc0-4cc9-860d-dc2a42ed8217",
                                            "eClass": "sysml:EnumerationUsage",
                                            "data": {
                                              "declaredName": "SystemEngineering",
                                              "elementId": "16bb4a92-9484-4d0c-b2c1-7b410df49c7b",
                                              "ownedRelationship": [
                                                {
                                                  "id": "397c400e-24cb-4d37-9c3a-cc53d1af5e62",
                                                  "eClass": "sysml:FeatureValue",
                                                  "data": {
                                                    "elementId": "d971b9b6-a9b9-4e7d-8b60-d0237ad54dbe",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "c30bfd4b-cd07-4e42-9af4-dd5504b0be7e",
                                                        "eClass": "sysml:LiteralString",
                                                        "data": {
                                                          "elementId": "2a0730a9-86e6-45bd-9080-dac018899cdb",
                                                          "value": "System Engineering"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    }
                                  ],
                                  "isAbstract": true
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "d68ce9d5-3920-4c5a-b632-1d627a84f060",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "bcb491fd-574e-43d2-9c18-c01d5dc34f7c",
                            "ownedRelatedElement": [
                              {
                                "id": "ef8adaa8-5b36-41ee-bd15-5e1dbe334dc4",
                                "eClass": "sysml:PartDefinition",
                                "data": {
                                  "declaredName": "Component",
                                  "elementId": "0bab9a5b-37e1-48a7-a66b-42594664e3a9",
                                  "ownedRelationship": [
                                    {
                                      "id": "5e4e8023-23cb-4341-9a90-ca9c0e56b01e",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "e639e1d4-0934-4d19-b922-525519fc04b9",
                                        "subclassifier": "ef8adaa8-5b36-41ee-bd15-5e1dbe334dc4",
                                        "superclassifier": "ac93c85b-3e7f-460c-8606-d15e278d0663"
                                      }
                                    },
                                    {
                                      "id": "3706376f-4169-47fa-9b45-9c4a382ad138",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "ffc4f9ba-1a07-4956-894d-2d4fe937ad18",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "50f0ed0c-1a75-4c59-8461-5cf0f5b1df36",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "3fd86d2c-f3a0-41f6-b818-cdfc08400f58",
                                              "body": "A generic Arcadia component, used across all Arcadia engineering perspectives."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    },
                                    {
                                      "id": "14fcf9f0-7179-43af-8664-4e93bf637667",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "5459e80a-aea1-45de-9efe-ddb5262d9d50",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "6cb866a6-246d-405c-8004-2c3f08a4d5f7",
                                            "eClass": "sysml:AttributeUsage",
                                            "data": {
                                              "declaredName": "isActor",
                                              "elementId": "788af237-a544-4002-9f0f-568cc4e54eba",
                                              "ownedRelationship": [
                                                {
                                                  "id": "80e88972-cfd7-47f2-8bcc-f4105aca101a",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "81532891-33b5-47f5-8a40-4433af1e765e",
                                                    "type": "sysml:DataType kermllibrary:///b2c6dd37-2084-3ce4-9ce2-580fdf30629c#d1e9242d-b2e3-5270-bf69-4f4fb0447193",
                                                    "typedFeature": "6cb866a6-246d-405c-8004-2c3f08a4d5f7"
                                                  }
                                                },
                                                {
                                                  "id": "cdf22a40-4b25-477d-9d66-11468eaaaf61",
                                                  "eClass": "sysml:FeatureValue",
                                                  "data": {
                                                    "elementId": "76ecccad-d61a-486b-a902-0777d974f909",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "756940e5-f119-419d-b515-a6e2d767387a",
                                                        "eClass": "sysml:LiteralBoolean",
                                                        "data": {
                                                          "elementId": "4194f2dd-d9f7-4182-9cd5-454c9e3d5cd2"
                                                        }
                                                      }
                                                    ],
                                                    "isDefault": true
                                                  }
                                                },
                                                {
                                                  "id": "bbcea815-dfe4-4a9b-84b3-53e75001e6bd",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "bbcea815-dfe4-4a9b-84b3-53e75001e6bd",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "dc13aeab-086c-44c2-985a-48192894dad7",
                                                        "eClass": "sysml:Multiplicity",
                                                        "data": {
                                                          "elementId": "dc13aeab-086c-44c2-985a-48192894dad7"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "30f5a8d9-6e85-4989-b4c8-cf54f4e720e8",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "bd161f39-2ae2-4c41-8ac7-fdd0686dc157",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "975a4186-1ab8-44c3-b91a-821c2f19bc90",
                                            "eClass": "sysml:AttributeUsage",
                                            "data": {
                                              "declaredName": "isHuman",
                                              "elementId": "0b7fe8ea-e97d-49c6-8063-d17c9c08a4dc",
                                              "ownedRelationship": [
                                                {
                                                  "id": "53b87f04-9fb9-4687-b347-69c18b4d5306",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "11cfc2fa-57c3-48a5-81a8-2db6d8b2dcc5",
                                                    "type": "sysml:DataType kermllibrary:///b2c6dd37-2084-3ce4-9ce2-580fdf30629c#d1e9242d-b2e3-5270-bf69-4f4fb0447193",
                                                    "typedFeature": "975a4186-1ab8-44c3-b91a-821c2f19bc90"
                                                  }
                                                },
                                                {
                                                  "id": "a3da32ae-3ee9-4f99-bbaa-cec264ba0688",
                                                  "eClass": "sysml:FeatureValue",
                                                  "data": {
                                                    "elementId": "9a5dac7e-5342-43c3-baa6-d9ae6de64578",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "bd9a1abd-d244-4705-bb60-d3ffc011a6eb",
                                                        "eClass": "sysml:LiteralBoolean",
                                                        "data": {
                                                          "elementId": "f37f3fd7-4cac-4fb1-b631-3a07999d233d"
                                                        }
                                                      }
                                                    ],
                                                    "isDefault": true
                                                  }
                                                },
                                                {
                                                  "id": "23562ffb-32ad-47c2-86fe-7b77c527d33e",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "23562ffb-32ad-47c2-86fe-7b77c527d33e",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "33f5129a-b818-464e-a616-7be878655bc3",
                                                        "eClass": "sysml:Multiplicity",
                                                        "data": {
                                                          "elementId": "33f5129a-b818-464e-a616-7be878655bc3"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "cdda5d82-963c-4132-88e7-0ae0aa46ceb9",
                                      "eClass": "sysml:Membership",
                                      "data": {
                                        "elementId": "6a1db653-de2c-42d4-85fc-edd2216389e3",
                                        "memberName": "allocatedFunctions",
                                        "memberElement": "sysml:ActionUsage sysmllibrary:///aaa2616e-4ab8-307b-8c03-04cd78bf022d#0856ed9f-5115-58b3-a51f-ba54aca3dce5"
                                      }
                                    },
                                    {
                                      "id": "8a93416d-9328-4a93-8e1e-d9d14c5644d5",
                                      "eClass": "sysml:Membership",
                                      "data": {
                                        "elementId": "ae7b82f5-7889-490c-9399-486a4f23c1ba",
                                        "memberName": "subComponents",
                                        "memberElement": "sysml:PartUsage sysmllibrary:///e6b02dfd-1953-3a59-8693-6b555c462097#a44baa93-a4d0-535d-b879-44a30575f348"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "2ffd63f4-5ef4-4035-886d-1c9988460cae",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "2ffd63f4-5ef4-4035-886d-1c9988460cae",
                            "ownedRelatedElement": [
                              {
                                "id": "735718b9-441b-4826-8a41-d7046e9449aa",
                                "eClass": "sysml:PartDefinition",
                                "data": {
                                  "declaredName": "NodeComponent",
                                  "elementId": "735718b9-441b-4826-8a41-d7046e9449aa",
                                  "ownedRelationship": [
                                    {
                                      "id": "e35d6d11-9ffb-450d-a1c5-2ac13d6915cb",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "e35d6d11-9ffb-450d-a1c5-2ac13d6915cb",
                                        "subclassifier": "735718b9-441b-4826-8a41-d7046e9449aa",
                                        "superclassifier": "ef8adaa8-5b36-41ee-bd15-5e1dbe334dc4"
                                      }
                                    },
                                    {
                                      "id": "f3967804-b205-4356-85b2-80aca6914f58",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "f3967804-b205-4356-85b2-80aca6914f58",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "ad3cd6f5-5d22-46f8-a7e1-3669d4e32a42",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "ad3cd6f5-5d22-46f8-a7e1-3669d4e32a42",
                                              "body": "A Physical Architecture component of Node nature: a physical platform that hosts deployed components,\r\n\t\t * Behavior Components or Node Components (see Deployment). The actors of the Physical Architecture are Node Components."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "8e0c4217-4734-4101-aa9d-a47104c322a4",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "8e0c4217-4734-4101-aa9d-a47104c322a4",
                            "ownedRelatedElement": [
                              {
                                "id": "70e7afcc-4a8d-4b50-8f4f-b782699ddb06",
                                "eClass": "sysml:PartDefinition",
                                "data": {
                                  "declaredName": "BehaviorComponent",
                                  "elementId": "70e7afcc-4a8d-4b50-8f4f-b782699ddb06",
                                  "ownedRelationship": [
                                    {
                                      "id": "992cc6b7-9da1-4a9f-808b-04fe7869aad6",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "992cc6b7-9da1-4a9f-808b-04fe7869aad6",
                                        "subclassifier": "70e7afcc-4a8d-4b50-8f4f-b782699ddb06",
                                        "superclassifier": "ef8adaa8-5b36-41ee-bd15-5e1dbe334dc4"
                                      }
                                    },
                                    {
                                      "id": "039518e2-bf04-4e1c-8d4c-e67ccda3bf1f",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "039518e2-bf04-4e1c-8d4c-e67ccda3bf1f",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "aaedfe57-0773-4783-8547-6e665a7a2917",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "aaedfe57-0773-4783-8547-6e665a7a2917",
                                              "body": "A Physical Architecture component of Behavior nature: it carries allocated functions and component exchanges,\r\n\t\t * and is deployed on a Node Component, not contained in it (see Deployment)."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "86579a69-be3c-44da-b069-756c985e8d52",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "86579a69-be3c-44da-b069-756c985e8d52",
                            "ownedRelatedElement": [
                              {
                                "id": "846cd787-54bb-43ac-9132-5160250244dc",
                                "eClass": "sysml:AllocationDefinition",
                                "data": {
                                  "declaredName": "Deployment",
                                  "elementId": "846cd787-54bb-43ac-9132-5160250244dc",
                                  "ownedRelationship": [
                                    {
                                      "id": "93b1ed2d-cfa7-4a79-94a9-8381288602fd",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "93b1ed2d-cfa7-4a79-94a9-8381288602fd",
                                        "subclassifier": "846cd787-54bb-43ac-9132-5160250244dc",
                                        "superclassifier": "ac93c85b-3e7f-460c-8606-d15e278d0663"
                                      }
                                    },
                                    {
                                      "id": "08f7c333-94e0-4400-93c2-7bc40d504dcd",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "08f7c333-94e0-4400-93c2-7bc40d504dcd",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "0df64153-39d5-44e9-bfa6-25b2981e428f",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "0df64153-39d5-44e9-bfa6-25b2981e428f",
                                              "body": "A generic Arcadia Deployment, used in the Physical Architecture: a component (deployedElement) is deployed on\r\n\t\t * another component (location), instead of being contained in it. Typically a Behavior Component or a Node Component\r\n\t\t * is deployed on a Node Component.\r\n\t\t * A Deployment is stored in the location component, and is written\r\n\t\t * 'allocation : Deployment allocate <deployed component> to self;'."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    },
                                    {
                                      "id": "669df72e-1e18-49d4-9d5d-1862b505cfd2",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "669df72e-1e18-49d4-9d5d-1862b505cfd2",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "a68daad5-5c0f-4886-bfdb-e96f19d8ba30",
                                            "eClass": "sysml:ReferenceUsage",
                                            "data": {
                                              "declaredName": "deployedElement",
                                              "elementId": "a68daad5-5c0f-4886-bfdb-e96f19d8ba30",
                                              "ownedRelationship": [
                                                {
                                                  "id": "2e2de4c0-ed19-48bd-8e6c-58892e6e08d2",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "2e2de4c0-ed19-48bd-8e6c-58892e6e08d2",
                                                    "type": "ef8adaa8-5b36-41ee-bd15-5e1dbe334dc4",
                                                    "typedFeature": "a68daad5-5c0f-4886-bfdb-e96f19d8ba30"
                                                  }
                                                },
                                                {
                                                  "id": "66c3093f-f3d6-4c4b-be55-303b819d74ac",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "66c3093f-f3d6-4c4b-be55-303b819d74ac",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "2f92d001-bfbd-40d5-9ec7-1232acd073a8",
                                                        "eClass": "sysml:Multiplicity",
                                                        "data": {
                                                          "elementId": "2f92d001-bfbd-40d5-9ec7-1232acd073a8"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ],
                                              "isEnd": true
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "925d1149-ad74-4c5f-a028-38587a8953e8",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "925d1149-ad74-4c5f-a028-38587a8953e8",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "39227930-d7b5-4248-8355-b94ab8cf2557",
                                            "eClass": "sysml:ReferenceUsage",
                                            "data": {
                                              "declaredName": "location",
                                              "elementId": "39227930-d7b5-4248-8355-b94ab8cf2557",
                                              "ownedRelationship": [
                                                {
                                                  "id": "33f0123d-5c00-4240-aa9b-574a5272e5f9",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "33f0123d-5c00-4240-aa9b-574a5272e5f9",
                                                    "type": "ef8adaa8-5b36-41ee-bd15-5e1dbe334dc4",
                                                    "typedFeature": "39227930-d7b5-4248-8355-b94ab8cf2557"
                                                  }
                                                },
                                                {
                                                  "id": "7db5f085-a621-4ff0-b4a1-5207b215dafb",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "7db5f085-a621-4ff0-b4a1-5207b215dafb",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "d0de6d00-9b9f-44a1-a211-3aea7acb2a6c",
                                                        "eClass": "sysml:Multiplicity",
                                                        "data": {
                                                          "elementId": "d0de6d00-9b9f-44a1-a211-3aea7acb2a6c"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ],
                                              "isEnd": true
                                            }
                                          }
                                        ]
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "4ff371ba-f59f-47d9-920d-a7dc7ad961b7",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "4048de57-bf84-4ba6-b0ec-cbd9254caee5",
                            "ownedRelatedElement": [
                              {
                                "id": "e58fcb03-96c0-42b4-94a6-9470cf81c4d3",
                                "eClass": "sysml:PortDefinition",
                                "data": {
                                  "declaredName": "ComponentPort",
                                  "elementId": "386acf76-16db-4744-9a83-d84aece9c142",
                                  "ownedRelationship": [
                                    {
                                      "id": "5fb92047-a416-4a8d-a7ca-9bed50a89645",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "926f6620-92c9-4db4-af1d-96852789376b",
                                        "subclassifier": "e58fcb03-96c0-42b4-94a6-9470cf81c4d3",
                                        "superclassifier": "ac93c85b-3e7f-460c-8606-d15e278d0663"
                                      }
                                    },
                                    {
                                      "id": "3606c8f0-8d78-489b-9877-27ddad700f1a",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "1a895ee5-09e5-4ae9-bbf6-605c3fa0233b",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "21209df6-9053-4ad9-8a00-73709f2d726a",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "74abe2ce-8da5-463c-a496-1cb3f4ac04b5",
                                              "body": "A generic Arcadia Component Port, used across all Arcadia engineering perspectives."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    },
                                    {
                                      "id": "d03bb710-f02f-4c55-855c-ce86e03d5e47",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "39bdc5d1-e345-4645-810d-d370e7057181",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "e957eb59-f51f-47a7-968b-6df977c88714",
                                            "eClass": "sysml:AttributeUsage",
                                            "data": {
                                              "declaredName": "portDirection",
                                              "elementId": "878cfe43-5746-4efe-8277-7dcb3d673e71",
                                              "ownedRelationship": [
                                                {
                                                  "id": "cec2264f-c289-4f92-ae74-f4efa41d6278",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "11f7f9d5-4ea4-4f41-aea5-e76884758c04",
                                                    "type": "sysml:DataType kermllibrary:///e85548ea-3303-3b94-9a96-00f56f55c7e4#6b33a9f9-3734-59a8-85a6-1436ba399ccf",
                                                    "typedFeature": "e957eb59-f51f-47a7-968b-6df977c88714"
                                                  }
                                                },
                                                {
                                                  "id": "44606cd7-2dc0-493e-b105-63d83a10097e",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "44606cd7-2dc0-493e-b105-63d83a10097e",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "7a20f8de-3933-4014-b019-14860ec73722",
                                                        "eClass": "sysml:Multiplicity",
                                                        "data": {
                                                          "elementId": "7a20f8de-3933-4014-b019-14860ec73722"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "a2f60a33-3b89-4db1-923d-55bb571796b1",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "d719b760-5128-437a-ab58-1a7c08a52997",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "7697688b-2095-463c-acbe-6d0d8390a649",
                                            "eClass": "sysml:ItemUsage",
                                            "data": {
                                              "declaredName": "allocatedFunctionPorts",
                                              "elementId": "1e45618d-dcb2-4566-b12a-cd84ae20b852",
                                              "ownedRelationship": [
                                                {
                                                  "id": "92a182b1-a96a-4b79-9c53-c7194c967bd5",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "3f750cd0-b9ba-4e48-87d0-06a52983af2c",
                                                    "type": "6962e478-c361-45e8-a5a2-fe1766634f39",
                                                    "typedFeature": "7697688b-2095-463c-acbe-6d0d8390a649"
                                                  }
                                                },
                                                {
                                                  "id": "5f626292-b7d4-4978-a35a-2b147b54b380",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "00bdd768-8dd8-4e41-a8e6-806eb603edae",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "205d781f-aef5-43b3-9758-b8f6dd055c29",
                                                        "eClass": "sysml:MultiplicityRange",
                                                        "data": {
                                                          "elementId": "61ed2aa3-4640-4ac1-8e55-a3c7d8ebc057",
                                                          "ownedRelationship": [
                                                            {
                                                              "id": "d25f0d55-3196-45df-92a5-620e19608197",
                                                              "eClass": "sysml:OwningMembership",
                                                              "data": {
                                                                "elementId": "f1d22b52-38e8-4bf9-a802-be809361cc55",
                                                                "ownedRelatedElement": [
                                                                  {
                                                                    "id": "8bffc508-9ba8-4e29-ae6b-6a1e0c93da7a",
                                                                    "eClass": "sysml:LiteralInfinity",
                                                                    "data": {
                                                                      "elementId": "acdaf094-fd00-42dc-bfaf-dbbb687099ee"
                                                                    }
                                                                  }
                                                                ]
                                                              }
                                                            }
                                                          ]
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "6cdbfe45-8bfb-43b9-aee0-e61a0557ba7a",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "24fe1c88-2cba-4c60-b4da-f36d90cc4412",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "1a5c5888-f553-4742-aab1-c03905ea2912",
                                            "eClass": "sysml:ConjugatedPortDefinition",
                                            "data": {
                                              "elementId": "6af3403c-1af3-4d68-a198-6cfcc5e35ada",
                                              "ownedRelationship": [
                                                {
                                                  "id": "27bac6aa-4d99-44c2-b0a1-30970f5826fd",
                                                  "eClass": "sysml:PortConjugation",
                                                  "data": {
                                                    "elementId": "ab265b81-238d-4ac6-9cc1-fef779c38621",
                                                    "conjugatedType": "1a5c5888-f553-4742-aab1-c03905ea2912",
                                                    "originalPortDefinition": "e58fcb03-96c0-42b4-94a6-9470cf81c4d3"
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "570d18a6-ecf6-4a45-9274-e0d26559606d",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "3ed24fb1-beee-4564-a922-63277cb8fafc",
                            "ownedRelatedElement": [
                              {
                                "id": "beb716cc-e5ca-430a-81f8-7a5cfb521e44",
                                "eClass": "sysml:InterfaceDefinition",
                                "data": {
                                  "declaredName": "ComponentExchange",
                                  "elementId": "43c784f5-05c6-48f1-8649-521b9df28748",
                                  "ownedRelationship": [
                                    {
                                      "id": "aa401990-7cfb-4ea7-a05d-01bf39442081",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "a4cfb7c8-af17-4435-805b-fbfeb87728cc",
                                        "subclassifier": "beb716cc-e5ca-430a-81f8-7a5cfb521e44",
                                        "superclassifier": "ac93c85b-3e7f-460c-8606-d15e278d0663"
                                      }
                                    },
                                    {
                                      "id": "fc359c64-84c1-4a32-acb9-06a4ff72008f",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "795f7292-e1d6-41c4-87e4-36030f328020",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "d83af01a-38e3-42bf-85a9-cd4f65b2c85c",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "8087e3c4-11d9-42b6-aa02-23e0dd048053",
                                              "body": "A generic Component Exchange, used across all Arcadia engineering perspectives.\r\n    \t * Functional Exchanges are allocated to a Component Exchange with ExchangeAllocation usages\r\n    \t * (see ExchangeAllocation); the list of allocated Functional Exchanges is derived by tooling."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    },
                                    {
                                      "id": "f4902612-2210-4665-b0b3-fddd02481241",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "a7837889-5c4f-4a51-a421-3f751db7c30f",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "e34c5b4c-b1ee-42a1-ba7a-9239ef4c4328",
                                            "eClass": "sysml:PortUsage",
                                            "data": {
                                              "declaredName": "cp1",
                                              "elementId": "6a0b56dd-9dee-418a-b7c7-d1cb70678f6c",
                                              "ownedRelationship": [
                                                {
                                                  "id": "a10d1283-eb05-462b-bf66-90c65f3e1791",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "be119bfc-fcb1-427c-85f4-ff17729d025c",
                                                    "type": "e58fcb03-96c0-42b4-94a6-9470cf81c4d3",
                                                    "typedFeature": "e34c5b4c-b1ee-42a1-ba7a-9239ef4c4328"
                                                  }
                                                },
                                                {
                                                  "id": "15d3e461-1fa1-42f2-9ecc-8c1bd8ef4be2",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "15d3e461-1fa1-42f2-9ecc-8c1bd8ef4be2",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "9b2817b4-5d20-42c9-9632-59fa32a67bbd",
                                                        "eClass": "sysml:Multiplicity",
                                                        "data": {
                                                          "elementId": "9b2817b4-5d20-42c9-9632-59fa32a67bbd"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ],
                                              "isEnd": true
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "db03e9b2-7041-42a0-a622-a972c30333e8",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "ac99106e-e2bc-4663-b119-596ca02ead07",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "3c1d3e4d-aa4b-44d7-a6f9-90b60d7af1f6",
                                            "eClass": "sysml:PortUsage",
                                            "data": {
                                              "declaredName": "cp2",
                                              "elementId": "85628f8d-77ed-43be-b349-126f7deb1ad2",
                                              "ownedRelationship": [
                                                {
                                                  "id": "0b0654d9-e115-488f-a5bd-f3a0b3142903",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "0daebf00-435b-457e-a5fa-e5ce35979167",
                                                    "type": "e58fcb03-96c0-42b4-94a6-9470cf81c4d3",
                                                    "typedFeature": "3c1d3e4d-aa4b-44d7-a6f9-90b60d7af1f6"
                                                  }
                                                },
                                                {
                                                  "id": "d7db0d18-c5cc-424e-9c65-c83b40562641",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "d7db0d18-c5cc-424e-9c65-c83b40562641",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "29abea5c-c5db-4fac-84de-b1458dd220a3",
                                                        "eClass": "sysml:Multiplicity",
                                                        "data": {
                                                          "elementId": "29abea5c-c5db-4fac-84de-b1458dd220a3"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ],
                                              "isEnd": true
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "6ace763e-9fe8-40f5-ba13-c66694fd959a",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "1a5f4979-9074-4b01-a351-67e134af845c",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "24360789-81a4-4999-b16a-e74593b65983",
                                            "eClass": "sysml:ItemUsage",
                                            "data": {
                                              "declaredName": "allocatedExchangeItems",
                                              "elementId": "b19b9c7a-f2f8-43e8-a180-0ef52bcc982f",
                                              "ownedRelationship": [
                                                {
                                                  "id": "fd942a14-6a7b-4736-90d1-423ac3961090",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "92470723-4f1e-426b-a826-ae71907f6342",
                                                    "type": "6962e478-c361-45e8-a5a2-fe1766634f39",
                                                    "typedFeature": "24360789-81a4-4999-b16a-e74593b65983"
                                                  }
                                                },
                                                {
                                                  "id": "3b965132-fe2a-4835-9a7b-d9c425f9aa06",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "fb0c0c84-24ca-4a1c-bbb3-352e4cd1de85",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "5aa9de91-5269-4c40-b653-e0a59275a66b",
                                                        "eClass": "sysml:MultiplicityRange",
                                                        "data": {
                                                          "elementId": "79329977-cc3a-4ac7-9fba-d168231229df",
                                                          "ownedRelationship": [
                                                            {
                                                              "id": "dd7dff21-add4-439b-a530-32c2ebd02813",
                                                              "eClass": "sysml:OwningMembership",
                                                              "data": {
                                                                "elementId": "f502a0e1-f3aa-46d1-beed-8b6562f65293",
                                                                "ownedRelatedElement": [
                                                                  {
                                                                    "id": "18f63a7b-22c9-4f2d-88ac-ba26d1b2e93c",
                                                                    "eClass": "sysml:LiteralInfinity",
                                                                    "data": {
                                                                      "elementId": "2f486df5-41c6-4a3d-8fb6-3df2575d31fe"
                                                                    }
                                                                  }
                                                                ]
                                                              }
                                                            }
                                                          ]
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "035b9ff5-8e92-4aca-afbe-ae0186d2d27f",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "c8efbd1a-cc9d-42a0-996d-8deeb086148b",
                            "ownedRelatedElement": [
                              {
                                "id": "219d2a1f-0ddb-447c-b147-f1f3f5a61c19",
                                "eClass": "sysml:ActionDefinition",
                                "data": {
                                  "declaredName": "Function",
                                  "elementId": "60271a26-38b2-403c-b6b8-166ec135979d",
                                  "ownedRelationship": [
                                    {
                                      "id": "69aa1b0c-cfe6-4b0d-822d-59b252d43040",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "74cc8f5c-47a2-4104-9acb-27a11a112c7f",
                                        "subclassifier": "219d2a1f-0ddb-447c-b147-f1f3f5a61c19",
                                        "superclassifier": "ac93c85b-3e7f-460c-8606-d15e278d0663"
                                      }
                                    },
                                    {
                                      "id": "80b1501e-c1c3-4147-9c9c-126d4f4e58c4",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "9c03ea29-7647-4a9e-8463-4478d38d1374",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "3db4361d-1e31-4c1b-af46-772f06657aef",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "a4fdce6c-285a-467e-a4d4-aa35969da02f",
                                              "body": "A  generic Arcadia Function, used across all Arcadia engineering perspectives."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "7fd4e3be-5619-4110-923c-730162b06bf0",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "b16ba058-ab4d-40e9-816b-0796fd96699a",
                            "ownedRelatedElement": [
                              {
                                "id": "492ddac7-e63e-4a1d-a1df-f740e13fbcee",
                                "eClass": "sysml:ActionDefinition",
                                "data": {
                                  "declaredName": "FunctionalChain",
                                  "elementId": "2c93bc7f-0668-4b9b-9e2c-435c13fe9d1b",
                                  "ownedRelationship": [
                                    {
                                      "id": "11ce248e-5ff3-4683-98ca-6803bf86977b",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "c326add7-2b51-47f7-873f-bb9c66d7463c",
                                        "subclassifier": "492ddac7-e63e-4a1d-a1df-f740e13fbcee",
                                        "superclassifier": "ac93c85b-3e7f-460c-8606-d15e278d0663"
                                      }
                                    },
                                    {
                                      "id": "0e3ccd34-6f5e-4ee2-9627-c0d4837b38d4",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "2083d89d-968f-4ca8-97e4-6bf3ac9d8f12",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "6604d9f9-d7af-489e-8e1f-cff7301e8ab3",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "becb503e-d744-4424-90a0-ec9c49c1340a",
                                              "body": "A  generic Arcadia Functional Chain, used across all Arcadia engineering perspectives."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    },
                                    {
                                      "id": "b8fbbcfb-e99f-4697-a92d-61b8516ad42d",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "52cfdb40-8a04-4a95-a9e4-a218c1bc328a",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "2af72cda-4a25-4efa-a6f6-80bd647089f4",
                                            "eClass": "sysml:ReferenceUsage",
                                            "data": {
                                              "declaredName": "involvedFunctionalExchanges",
                                              "elementId": "516f9e97-fab8-4866-87ba-34d01b767a0f",
                                              "ownedRelationship": [
                                                {
                                                  "id": "f2e1dfe0-13ca-40fb-827a-cd7fca4417d5",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "fbfa725f-b85d-405c-af7c-f55dc0c6abed",
                                                    "type": "6ca0b603-9ee6-49da-8c2a-16f7dc11506d",
                                                    "typedFeature": "2af72cda-4a25-4efa-a6f6-80bd647089f4"
                                                  }
                                                },
                                                {
                                                  "id": "c996c919-e587-4575-84a1-00c50a25c66b",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "8782e4e4-7f1a-4e06-b1b3-b7a9bb117c61",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "2b51824c-107f-448f-9c54-93809cafb58e",
                                                        "eClass": "sysml:MultiplicityRange",
                                                        "data": {
                                                          "elementId": "65a5a0d7-24a5-4639-a9e8-8dc327dfb126",
                                                          "ownedRelationship": [
                                                            {
                                                              "id": "0b443680-51ae-48c5-8751-96fb01332536",
                                                              "eClass": "sysml:OwningMembership",
                                                              "data": {
                                                                "elementId": "d4179114-0c3e-4b30-9be4-162bdaa6a7c5",
                                                                "ownedRelatedElement": [
                                                                  {
                                                                    "id": "10af8f35-e961-4548-9fd0-ed2eeeced4b2",
                                                                    "eClass": "sysml:LiteralInfinity",
                                                                    "data": {
                                                                      "elementId": "947cda2b-0eeb-4fad-886b-376419189d35"
                                                                    }
                                                                  }
                                                                ]
                                                              }
                                                            }
                                                          ]
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "284536de-15da-44d0-be4b-51f7c7a53bde",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "284536de-15da-44d0-be4b-51f7c7a53bde",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "aa4cf70a-5a15-41f6-a836-bf611c89c7fc",
                                            "eClass": "sysml:PerformActionUsage",
                                            "data": {
                                              "declaredName": "involvedFunctions",
                                              "elementId": "aa4cf70a-5a15-41f6-a836-bf611c89c7fc",
                                              "ownedRelationship": [
                                                {
                                                  "id": "9e924a52-e6a4-4697-91af-9f19a62508ff",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "9e924a52-e6a4-4697-91af-9f19a62508ff",
                                                    "type": "219d2a1f-0ddb-447c-b147-f1f3f5a61c19",
                                                    "typedFeature": "aa4cf70a-5a15-41f6-a836-bf611c89c7fc"
                                                  }
                                                },
                                                {
                                                  "id": "856058ff-0167-4c71-9c7c-0ae968617e51",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "856058ff-0167-4c71-9c7c-0ae968617e51",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "532d0506-3d89-4a2c-9bab-0c067d6235ef",
                                                        "eClass": "sysml:MultiplicityRange",
                                                        "data": {
                                                          "elementId": "532d0506-3d89-4a2c-9bab-0c067d6235ef",
                                                          "ownedRelationship": [
                                                            {
                                                              "id": "8508b08a-a679-450b-9869-a0694b13c65f",
                                                              "eClass": "sysml:OwningMembership",
                                                              "data": {
                                                                "elementId": "8508b08a-a679-450b-9869-a0694b13c65f",
                                                                "ownedRelatedElement": [
                                                                  {
                                                                    "id": "9b893326-a104-4b34-bb5c-a85ff23ca0af",
                                                                    "eClass": "sysml:LiteralInfinity",
                                                                    "data": {
                                                                      "elementId": "9b893326-a104-4b34-bb5c-a85ff23ca0af"
                                                                    }
                                                                  }
                                                                ]
                                                              }
                                                            }
                                                          ]
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "7f76733f-539f-42fc-88b3-91508dffd512",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "7f76733f-539f-42fc-88b3-91508dffd512",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "01cd4ee6-db7b-43a9-b865-8feeb100480e",
                                            "eClass": "sysml:PerformActionUsage",
                                            "data": {
                                              "declaredName": "referencedFunctionalChains",
                                              "elementId": "01cd4ee6-db7b-43a9-b865-8feeb100480e",
                                              "ownedRelationship": [
                                                {
                                                  "id": "fb05dd2f-1133-4123-9ec5-9847e771ea0b",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "fb05dd2f-1133-4123-9ec5-9847e771ea0b",
                                                    "type": "492ddac7-e63e-4a1d-a1df-f740e13fbcee",
                                                    "typedFeature": "01cd4ee6-db7b-43a9-b865-8feeb100480e"
                                                  }
                                                },
                                                {
                                                  "id": "8c986778-9725-4825-b7c6-fc9666767600",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "8c986778-9725-4825-b7c6-fc9666767600",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "d50e6a46-4d2a-482a-83cc-e0f448c9c154",
                                                        "eClass": "sysml:MultiplicityRange",
                                                        "data": {
                                                          "elementId": "d50e6a46-4d2a-482a-83cc-e0f448c9c154",
                                                          "ownedRelationship": [
                                                            {
                                                              "id": "11aa2f25-af30-472e-a0c3-ab2380d445a8",
                                                              "eClass": "sysml:OwningMembership",
                                                              "data": {
                                                                "elementId": "11aa2f25-af30-472e-a0c3-ab2380d445a8",
                                                                "ownedRelatedElement": [
                                                                  {
                                                                    "id": "c137ddca-bcb2-4d57-8a01-69ca80e7303d",
                                                                    "eClass": "sysml:LiteralInfinity",
                                                                    "data": {
                                                                      "elementId": "c137ddca-bcb2-4d57-8a01-69ca80e7303d"
                                                                    }
                                                                  }
                                                                ]
                                                              }
                                                            }
                                                          ]
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "1dc2e959-5992-4cee-b40c-9a21cb7153fc",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "1455704c-fa2b-45b1-a7cf-f69b0fae17a9",
                            "ownedRelatedElement": [
                              {
                                "id": "6ca0b603-9ee6-49da-8c2a-16f7dc11506d",
                                "eClass": "sysml:FlowDefinition",
                                "data": {
                                  "declaredName": "FunctionalExchange",
                                  "elementId": "6ca0b603-9ee6-49da-8c2a-16f7dc11506d",
                                  "ownedRelationship": [
                                    {
                                      "id": "375d2cb8-4825-4188-aede-c6138ca12867",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "0b3bdd98-7667-4d0e-b6d6-32878d9a98e9",
                                        "subclassifier": "6ca0b603-9ee6-49da-8c2a-16f7dc11506d",
                                        "superclassifier": "ac93c85b-3e7f-460c-8606-d15e278d0663"
                                      }
                                    },
                                    {
                                      "id": "bd4dcb51-516a-44c7-af74-0203b11220f0",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "e3fabe98-f5a8-4e8f-a783-fc861223ee29",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "b02fbf43-be82-40fe-a995-f1b69fdea7a6",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "230f08bf-3be0-48d5-8289-a79c03e70641",
                                              "body": "A generic Arcadia Functional Exchange, used across all Arcadia engineering perspectives."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    },
                                    {
                                      "id": "d45e7e6d-9f1b-467e-ad43-7fcf7fa7ed6d",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "a714264b-7b0d-4c10-84c5-3bf9e653f4eb",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "076f32ad-cfbb-4a19-8d33-68230d90c2a2",
                                            "eClass": "sysml:ItemUsage",
                                            "data": {
                                              "elementId": "67baad8c-8bb2-432d-a797-4fd6a4ea863b",
                                              "ownedRelationship": [
                                                {
                                                  "id": "e7c8d9ef-bca2-47e1-863e-0c81c9e4622b",
                                                  "eClass": "sysml:Redefinition",
                                                  "data": {
                                                    "elementId": "e7c8d9ef-bca2-47e1-863e-0c81c9e4622b",
                                                    "redefinedFeature": "sysml:ReferenceUsage sysmllibrary:///cc6f4830-422d-34d0-9438-cc7a30e66fe5#02911600-e0a4-5839-b555-6cf43c11e57b",
                                                    "redefiningFeature": "076f32ad-cfbb-4a19-8d33-68230d90c2a2"
                                                  }
                                                },
                                                {
                                                  "id": "d52dcc3c-a692-4b0e-831a-a3911f41d2cb",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "4c3a51e7-f5d9-445f-b5f9-faba589776ed",
                                                    "type": "6962e478-c361-45e8-a5a2-fe1766634f39",
                                                    "typedFeature": "076f32ad-cfbb-4a19-8d33-68230d90c2a2"
                                                  }
                                                },
                                                {
                                                  "id": "56730424-bd94-4a4e-9a7c-1dcd3c62b683",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "a6e8950d-654f-4c7e-96a1-653b5163a666",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "23c04f18-a47d-4f77-b2e2-add094f67b8d",
                                                        "eClass": "sysml:MultiplicityRange",
                                                        "data": {
                                                          "elementId": "30106e52-9e15-4746-9953-fe84965cb635",
                                                          "ownedRelationship": [
                                                            {
                                                              "id": "b3485a47-4778-414d-b05c-007d6e4996b4",
                                                              "eClass": "sysml:OwningMembership",
                                                              "data": {
                                                                "elementId": "5a519861-3921-4806-aaa2-7fba1139c35e",
                                                                "ownedRelatedElement": [
                                                                  {
                                                                    "id": "b5ef2eeb-9def-42e2-a35e-c27300b9680d",
                                                                    "eClass": "sysml:LiteralInfinity",
                                                                    "data": {
                                                                      "elementId": "40948d5c-2d24-484a-a11b-9aad7c8fed26"
                                                                    }
                                                                  }
                                                                ]
                                                              }
                                                            }
                                                          ]
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "8e39f101-5410-409c-9583-2e386c638205",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "61098589-133d-44e1-8d86-6b9fb9087860",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "723e723f-72ac-41e4-8c48-420c99c2a929",
                                            "eClass": "sysml:ReferenceUsage",
                                            "data": {
                                              "declaredName": "source",
                                              "elementId": "5744659f-6da0-4760-813b-3bfa50ba9bfc",
                                              "ownedRelationship": [
                                                {
                                                  "id": "441df43d-a30c-4fc3-b4e1-17e2677a845c",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "664610e5-3979-4684-ab63-ebec4d0d9a95",
                                                    "type": "219d2a1f-0ddb-447c-b147-f1f3f5a61c19",
                                                    "typedFeature": "723e723f-72ac-41e4-8c48-420c99c2a929"
                                                  }
                                                },
                                                {
                                                  "id": "804f9115-7f18-4065-90ff-ff93306611e0",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "804f9115-7f18-4065-90ff-ff93306611e0",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "36f5be91-149f-4e48-8e21-90da997caf17",
                                                        "eClass": "sysml:Multiplicity",
                                                        "data": {
                                                          "elementId": "36f5be91-149f-4e48-8e21-90da997caf17"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ],
                                              "isEnd": true
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "1a605f77-33dc-4d8c-aa7a-d5c95b8bf906",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "cb91159d-b554-4adc-9900-82944513317c",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "07951146-3fd2-4767-a08c-4eb61e1e3f4d",
                                            "eClass": "sysml:ReferenceUsage",
                                            "data": {
                                              "declaredName": "target",
                                              "elementId": "85d8a5a1-617a-4b25-beeb-58a5f715c0a5",
                                              "ownedRelationship": [
                                                {
                                                  "id": "b9a3c362-73ec-40c6-8065-b53ebfaa58cb",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "b4e88110-004a-4aab-8fa0-0f1c3e09a68c",
                                                    "type": "219d2a1f-0ddb-447c-b147-f1f3f5a61c19",
                                                    "typedFeature": "07951146-3fd2-4767-a08c-4eb61e1e3f4d"
                                                  }
                                                },
                                                {
                                                  "id": "4be54a1c-ff94-41c2-b27f-99a1a9a8f916",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "4be54a1c-ff94-41c2-b27f-99a1a9a8f916",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "17d42170-3a72-4dcb-abac-2384c9e81946",
                                                        "eClass": "sysml:Multiplicity",
                                                        "data": {
                                                          "elementId": "17d42170-3a72-4dcb-abac-2384c9e81946"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ],
                                              "isEnd": true
                                            }
                                          }
                                        ]
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "4650fb28-13f4-4fca-ad98-b130d6385613",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "ceae59ff-38fa-4604-a532-7104a63d6c7b",
                            "ownedRelatedElement": [
                              {
                                "id": "b8b1374b-50e7-473e-a457-04c6f54396b3",
                                "eClass": "sysml:AllocationDefinition",
                                "data": {
                                  "declaredName": "ExchangeAllocation",
                                  "elementId": "767dbd9d-fc70-4d79-b2c8-67e159c9464f",
                                  "ownedRelationship": [
                                    {
                                      "id": "d4cad9fa-2499-43dc-b7c5-b0927d377c65",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "13b9fea6-fe64-4796-8e40-4c3dd366e18d",
                                        "subclassifier": "b8b1374b-50e7-473e-a457-04c6f54396b3",
                                        "superclassifier": "ac93c85b-3e7f-460c-8606-d15e278d0663"
                                      }
                                    },
                                    {
                                      "id": "cb41f6f8-ee50-4aca-b06c-0ee0de94cd18",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "55bb6c5c-3733-4f38-8381-5daa4fff1de8",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "3d2725ba-c619-40e3-a407-b2ee7540ff8e",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "1aaf885a-e545-4fc5-afbc-dd9a3fe1d2f0",
                                              "body": "A generic Arcadia Exchange Allocation, used across all Arcadia engineering perspectives.\r\n\t     * An Exchange Allocation is owned by the Component Exchange it allocates to, and is written\r\n\t     * 'allocation : ExchangeAllocation allocate <functional exchange> to self;'."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    },
                                    {
                                      "id": "594a62f4-22f7-4060-b489-75623a8e93ce",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "7453d71d-da7f-4b73-bbe8-3fe0dd434daa",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "33645765-6d3d-432c-ba92-13462a6b7116",
                                            "eClass": "sysml:ReferenceUsage",
                                            "data": {
                                              "declaredName": "functionalExchange",
                                              "elementId": "4bfb3188-44bd-4585-b118-8c5878706465",
                                              "ownedRelationship": [
                                                {
                                                  "id": "37a1f27d-d152-4ad0-adb3-4ac5f5faffd6",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "e2c31219-3314-466a-b7a6-53623d7eb3f8",
                                                    "type": "6ca0b603-9ee6-49da-8c2a-16f7dc11506d",
                                                    "typedFeature": "33645765-6d3d-432c-ba92-13462a6b7116"
                                                  }
                                                },
                                                {
                                                  "id": "3b6d96b6-b1a2-47fe-937b-a3caf87891f8",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "3b6d96b6-b1a2-47fe-937b-a3caf87891f8",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "38f242ea-d423-403c-869f-4b90d1a3935e",
                                                        "eClass": "sysml:Multiplicity",
                                                        "data": {
                                                          "elementId": "38f242ea-d423-403c-869f-4b90d1a3935e"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ],
                                              "isEnd": true
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "7b9c87b7-28f8-4751-85e6-06c174a6549a",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "e1ff154f-aeb3-4385-b2f7-f67528ec62e0",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "1da47d11-9b35-4d58-8d75-9824cb4ebd91",
                                            "eClass": "sysml:ReferenceUsage",
                                            "data": {
                                              "declaredName": "componentExchange",
                                              "elementId": "8ce517c1-0176-4590-aef8-b109a40f22a1",
                                              "ownedRelationship": [
                                                {
                                                  "id": "f15fcd8e-3fd3-4af6-b190-4855cf6dcf9f",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "4a25b01a-1c8d-4542-9bdd-dc73552a9fee",
                                                    "type": "beb716cc-e5ca-430a-81f8-7a5cfb521e44",
                                                    "typedFeature": "1da47d11-9b35-4d58-8d75-9824cb4ebd91"
                                                  }
                                                },
                                                {
                                                  "id": "202365c1-37d5-4881-b49f-dc68960583f5",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "202365c1-37d5-4881-b49f-dc68960583f5",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "67057856-bcc9-4392-bf5b-31c05ec66039",
                                                        "eClass": "sysml:Multiplicity",
                                                        "data": {
                                                          "elementId": "67057856-bcc9-4392-bf5b-31c05ec66039"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ],
                                              "isEnd": true
                                            }
                                          }
                                        ]
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "981236d1-5a6e-4bb2-aaae-7e6117c5bbaa",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "981236d1-5a6e-4bb2-aaae-7e6117c5bbaa",
                            "ownedRelatedElement": [
                              {
                                "id": "0f8caa91-f258-40f6-ab30-dbd102a56949",
                                "eClass": "sysml:AllocationDefinition",
                                "data": {
                                  "declaredName": "Realization",
                                  "elementId": "0f8caa91-f258-40f6-ab30-dbd102a56949",
                                  "ownedRelationship": [
                                    {
                                      "id": "e5219faa-a56c-4fee-9ebf-ec4525a18cb5",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "e5219faa-a56c-4fee-9ebf-ec4525a18cb5",
                                        "subclassifier": "0f8caa91-f258-40f6-ab30-dbd102a56949",
                                        "superclassifier": "ac93c85b-3e7f-460c-8606-d15e278d0663"
                                      }
                                    },
                                    {
                                      "id": "aba68496-24dc-4be4-b93c-f3f7c473ccab",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "aba68496-24dc-4be4-b93c-f3f7c473ccab",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "cc272b15-ed2f-4b90-bcf5-5fb9a0116e79",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "cc272b15-ed2f-4b90-bcf5-5fb9a0116e79",
                                              "body": "A generic Arcadia Realization, used across all Arcadia engineering perspectives and for all kinds of\r\n\t     * Arcadia elements: an element (realizing) realizes an element of the previous engineering perspective (realized).\r\n\t     * A Realization is owned by the realizing element, and is written\r\n\t     * 'allocation : Realization allocate <realized element> to self;'.\r\n\t     * The 'realizes' and 'is realized by' navigations are derived by tooling and are not stored."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    },
                                    {
                                      "id": "b7731a16-f874-442c-951e-f18785790468",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "b7731a16-f874-442c-951e-f18785790468",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "5c7f685b-005c-4b0a-89c0-a17db0dedc86",
                                            "eClass": "sysml:ReferenceUsage",
                                            "data": {
                                              "declaredName": "realized",
                                              "elementId": "5c7f685b-005c-4b0a-89c0-a17db0dedc86",
                                              "ownedRelationship": [
                                                {
                                                  "id": "4b891de5-c6b6-4ea8-a32b-a2698b321225",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "4b891de5-c6b6-4ea8-a32b-a2698b321225",
                                                    "type": "ac93c85b-3e7f-460c-8606-d15e278d0663",
                                                    "typedFeature": "5c7f685b-005c-4b0a-89c0-a17db0dedc86"
                                                  }
                                                },
                                                {
                                                  "id": "148ce7f6-ca2f-49b0-ad9b-0d56fa5703fb",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "148ce7f6-ca2f-49b0-ad9b-0d56fa5703fb",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "bf0a6371-ced5-4408-ab99-847c1f3aea7d",
                                                        "eClass": "sysml:Multiplicity",
                                                        "data": {
                                                          "elementId": "bf0a6371-ced5-4408-ab99-847c1f3aea7d"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ],
                                              "isEnd": true
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "4be5e1ec-6ce7-48d5-8ab4-c408b89cbb56",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "4be5e1ec-6ce7-48d5-8ab4-c408b89cbb56",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "6db1684c-6ceb-475e-9f28-c65b09221670",
                                            "eClass": "sysml:ReferenceUsage",
                                            "data": {
                                              "declaredName": "realizing",
                                              "elementId": "6db1684c-6ceb-475e-9f28-c65b09221670",
                                              "ownedRelationship": [
                                                {
                                                  "id": "e2fac48b-e937-4b4b-96d1-f8fbf9871d95",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "e2fac48b-e937-4b4b-96d1-f8fbf9871d95",
                                                    "type": "ac93c85b-3e7f-460c-8606-d15e278d0663",
                                                    "typedFeature": "6db1684c-6ceb-475e-9f28-c65b09221670"
                                                  }
                                                },
                                                {
                                                  "id": "5592356d-d0f9-40f4-a3ea-a389309253b9",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "5592356d-d0f9-40f4-a3ea-a389309253b9",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "848c7e4d-f9a3-44cf-b617-3313df2ef710",
                                                        "eClass": "sysml:Multiplicity",
                                                        "data": {
                                                          "elementId": "848c7e4d-f9a3-44cf-b617-3313df2ef710"
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ],
                                              "isEnd": true
                                            }
                                          }
                                        ]
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "d7537938-5d2e-4400-a3a2-3ca5778391ed",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "534d03c1-3af5-40ea-bf63-b1140f3e593d",
                            "ownedRelatedElement": [
                              {
                                "id": "6962e478-c361-45e8-a5a2-fe1766634f39",
                                "eClass": "sysml:ItemDefinition",
                                "data": {
                                  "declaredName": "ExchangeItem",
                                  "elementId": "2cb6826d-b622-4245-8ea7-d6ace6f96a1e",
                                  "ownedRelationship": [
                                    {
                                      "id": "22178222-957b-47bc-88be-4ed8ee88372f",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "2e018bf1-a1c3-4622-879f-7b09c91d3924",
                                        "subclassifier": "6962e478-c361-45e8-a5a2-fe1766634f39",
                                        "superclassifier": "ac93c85b-3e7f-460c-8606-d15e278d0663"
                                      }
                                    },
                                    {
                                      "id": "da385630-3d79-4b62-b7f8-2dcfdfbceb2a",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "27f28ee2-96b0-4373-a800-09f5424f772c",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "fd311cfa-5b42-44b2-b7bf-9a8e9bae2ca5",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "ded71fb9-a421-4c98-9875-5e9d86098497",
                                              "body": "A generic Arcadia ExchangeItem, used across all Arcadia engineering perspectives."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "128bfcc9-e229-43e7-aa89-c375d97753df",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "5b125682-4b3e-45fa-b203-6d1ee193ae0e",
                            "ownedRelatedElement": [
                              {
                                "id": "cc83d7c5-52ab-46db-ab50-84d308ed0b3b",
                                "eClass": "sysml:OccurrenceDefinition",
                                "data": {
                                  "declaredName": "Capability",
                                  "elementId": "3e93426d-bf4b-40e6-aa4b-fffe79a8927c",
                                  "ownedRelationship": [
                                    {
                                      "id": "608a09a5-4bd3-4666-9395-b35944741b90",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "6b919740-c194-4d25-808a-d8970bbae1b9",
                                        "subclassifier": "cc83d7c5-52ab-46db-ab50-84d308ed0b3b",
                                        "superclassifier": "ac93c85b-3e7f-460c-8606-d15e278d0663"
                                      }
                                    },
                                    {
                                      "id": "8d8c7271-ba4e-4717-8248-8c594b391cd4",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "d16bd9fa-5188-476d-b027-8bd8ef6a7fc7",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "238718c4-b9e0-4e79-be14-4e76e69ee1bc",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "19ea26c3-a0e2-46b5-8749-1ce39d4680bb",
                                              "body": "A generic Arcadia Capability, used across all Arcadia engineering perspectives."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    },
                                    {
                                      "id": "4d221715-4f2a-47d8-bca5-1bf3c696b73b",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "8e6dee1a-792e-4875-98f1-0bbf74dcc5e1",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "bc2562c1-18f4-4f24-b859-1caecd63958c",
                                            "eClass": "sysml:ActionUsage",
                                            "data": {
                                              "declaredName": "involvedFunctions",
                                              "elementId": "b9961b56-4475-4a2f-8f37-475d33bc6226",
                                              "ownedRelationship": [
                                                {
                                                  "id": "524bee68-b84b-418c-afaf-ef4c7253d34d",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "a7ba8880-71e6-43c6-a856-9b5c7190f928",
                                                    "type": "219d2a1f-0ddb-447c-b147-f1f3f5a61c19",
                                                    "typedFeature": "bc2562c1-18f4-4f24-b859-1caecd63958c"
                                                  }
                                                },
                                                {
                                                  "id": "d0d8f1db-8c9d-4b73-a15d-d2a0dfedcd32",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "bf0beb27-134a-4e19-bc7f-109bb0612cc8",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "a5065b23-ed02-4435-a448-35cae0e23646",
                                                        "eClass": "sysml:MultiplicityRange",
                                                        "data": {
                                                          "elementId": "bba286fa-2dea-4862-a70c-3a7b42ebd7c8",
                                                          "ownedRelationship": [
                                                            {
                                                              "id": "c722a631-e0c6-4d81-b0f6-3210c77570ff",
                                                              "eClass": "sysml:OwningMembership",
                                                              "data": {
                                                                "elementId": "87e4fdc2-2387-44b8-b30a-24749c1bceb2",
                                                                "ownedRelatedElement": [
                                                                  {
                                                                    "id": "d93812e8-22e6-4bc4-9b61-94354f445118",
                                                                    "eClass": "sysml:LiteralInfinity",
                                                                    "data": {
                                                                      "elementId": "2099f38d-4f69-4cf7-ae16-2c1befbed233"
                                                                    }
                                                                  }
                                                                ]
                                                              }
                                                            }
                                                          ]
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "93abbb3d-3191-4b52-9bb3-ef6183be5c47",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "67933ad1-0c2e-488d-bf0f-bbd957366340",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "a257addf-90cc-4fdb-90e5-bc7935d1007e",
                                            "eClass": "sysml:ActionUsage",
                                            "data": {
                                              "declaredName": "involvedFunctionalChains",
                                              "elementId": "647d0635-07b0-4897-9995-4a02fb7baba1",
                                              "ownedRelationship": [
                                                {
                                                  "id": "e8482907-b689-4ba8-95b4-38f5fc106e0e",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "4d2241f0-0ae9-40d4-a405-3af8229d1ea4",
                                                    "type": "492ddac7-e63e-4a1d-a1df-f740e13fbcee",
                                                    "typedFeature": "a257addf-90cc-4fdb-90e5-bc7935d1007e"
                                                  }
                                                },
                                                {
                                                  "id": "04aa012f-ba65-445c-a4e8-3258a1435f28",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "0a33f4c8-9da1-452c-85ab-7a6164e23118",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "80663bc0-638f-4f34-a1bb-36ce0491bfaa",
                                                        "eClass": "sysml:MultiplicityRange",
                                                        "data": {
                                                          "elementId": "2614b778-556d-4c40-bd17-7fc205ad9b61",
                                                          "ownedRelationship": [
                                                            {
                                                              "id": "715b2327-6421-4486-b145-4ead6d3de048",
                                                              "eClass": "sysml:OwningMembership",
                                                              "data": {
                                                                "elementId": "d3f7976e-f4bc-44da-87a3-a6433ff32c48",
                                                                "ownedRelatedElement": [
                                                                  {
                                                                    "id": "f0eb34e1-997b-4f87-b4f8-34f9ed2128e0",
                                                                    "eClass": "sysml:LiteralInfinity",
                                                                    "data": {
                                                                      "elementId": "af91b990-b682-4f71-8b07-a0bbb1ba0d58"
                                                                    }
                                                                  }
                                                                ]
                                                              }
                                                            }
                                                          ]
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "a69f1b23-7a9f-4b74-9177-7c770f8d3d2b",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "d407294a-6f8e-4405-8820-d6a35c97d1e2",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "5b21a927-681f-4771-9778-590dbd4f4f88",
                                            "eClass": "sysml:PartUsage",
                                            "data": {
                                              "declaredName": "involvedComponents",
                                              "elementId": "a6c56db7-9700-4d60-a5e2-0b389a5786db",
                                              "ownedRelationship": [
                                                {
                                                  "id": "821c87d7-91d0-4fa8-8cbe-b1c266df440b",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "6c363779-7970-4d5b-a4eb-e103d430386c",
                                                    "type": "ef8adaa8-5b36-41ee-bd15-5e1dbe334dc4",
                                                    "typedFeature": "5b21a927-681f-4771-9778-590dbd4f4f88"
                                                  }
                                                },
                                                {
                                                  "id": "553df104-686b-4e39-84da-38f6b00e1e77",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "b938b41e-f24e-412a-85d1-a8b779e2c643",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "622fa45f-f80b-4bb4-bcd0-33fbd1b5307e",
                                                        "eClass": "sysml:MultiplicityRange",
                                                        "data": {
                                                          "elementId": "076022e3-4058-4354-8f99-b00ac6d25f1a",
                                                          "ownedRelationship": [
                                                            {
                                                              "id": "58aff045-4746-47f5-8b5d-68813ee4187a",
                                                              "eClass": "sysml:OwningMembership",
                                                              "data": {
                                                                "elementId": "398edc8b-4877-4cd8-aee3-4b5b0c2bf223",
                                                                "ownedRelatedElement": [
                                                                  {
                                                                    "id": "e61950b2-a7a9-4cb8-b744-2a4f0fa73431",
                                                                    "eClass": "sysml:LiteralInfinity",
                                                                    "data": {
                                                                      "elementId": "a0485152-e721-44cd-bafc-2254327cc317"
                                                                    }
                                                                  }
                                                                ]
                                                              }
                                                            }
                                                          ]
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "33facdba-b9a1-4d1f-99dc-af28689f36ad",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "43337836-9c2d-4df0-909c-25415c0876d3",
                            "ownedRelatedElement": [
                              {
                                "id": "28f484fc-13de-4100-bc44-78838b1874a4",
                                "eClass": "sysml:OccurrenceDefinition",
                                "data": {
                                  "declaredName": "Mission",
                                  "elementId": "99cca401-5ad6-4308-b34d-47e7754b7283",
                                  "ownedRelationship": [
                                    {
                                      "id": "c7452f9f-e2c8-4411-a336-f7279f74ce9f",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "2d0d32cf-c59a-468d-9759-1bc29670db95",
                                        "subclassifier": "28f484fc-13de-4100-bc44-78838b1874a4",
                                        "superclassifier": "ac93c85b-3e7f-460c-8606-d15e278d0663"
                                      }
                                    },
                                    {
                                      "id": "e016a9da-63a1-4f19-886b-f1b592ed439e",
                                      "eClass": "sysml:OwningMembership",
                                      "data": {
                                        "elementId": "e83015bd-ac00-4aae-8c93-5e92a053bc3a",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "acdbe685-790c-40e5-8ea7-1c9d713d63b5",
                                            "eClass": "sysml:Documentation",
                                            "data": {
                                              "elementId": "31a9a5b2-71da-4bdc-9df1-e6d9bd029342",
                                              "body": "A generic Arcadia Mission, used across all Arcadia engineering perspectives."
                                            }
                                          }
                                        ],
                                        "visibility": "private"
                                      }
                                    },
                                    {
                                      "id": "20a43198-0476-41d5-87ac-64cd0cd3d6a5",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "22a5b573-ba83-46d0-8d41-15da7a2a4b2d",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "5bf4ee3a-2d26-44bd-b1df-f056460ea926",
                                            "eClass": "sysml:PartUsage",
                                            "data": {
                                              "declaredName": "involvedComponents",
                                              "elementId": "3955cada-1bae-4d74-8884-5883c08e87b8",
                                              "ownedRelationship": [
                                                {
                                                  "id": "dd4627a0-7f31-4a87-92d8-cb5112123f96",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "d3ebbd52-3e43-426d-a53d-6eb35c7ad97a",
                                                    "type": "ef8adaa8-5b36-41ee-bd15-5e1dbe334dc4",
                                                    "typedFeature": "5bf4ee3a-2d26-44bd-b1df-f056460ea926"
                                                  }
                                                },
                                                {
                                                  "id": "10a3c671-f1c0-4d25-87ef-f35ce2a5f8d6",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "bae50b2a-403f-4f73-833a-29def74ad193",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "d44da0e4-bfb6-478f-9062-562bcc8e18bd",
                                                        "eClass": "sysml:MultiplicityRange",
                                                        "data": {
                                                          "elementId": "ead8620d-f081-4df2-98fa-39ec8a873adb",
                                                          "ownedRelationship": [
                                                            {
                                                              "id": "d3f622bd-559c-4d03-a803-bb7fffc99d14",
                                                              "eClass": "sysml:OwningMembership",
                                                              "data": {
                                                                "elementId": "22ddcd56-4d4b-47c2-9892-d5f3451e4f71",
                                                                "ownedRelatedElement": [
                                                                  {
                                                                    "id": "aa2330a5-4e74-4cb0-ab75-e134e030d2bb",
                                                                    "eClass": "sysml:LiteralInfinity",
                                                                    "data": {
                                                                      "elementId": "689fe77d-7d21-42b2-a55e-48cc3e80281e"
                                                                    }
                                                                  }
                                                                ]
                                                              }
                                                            }
                                                          ]
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    },
                                    {
                                      "id": "e4fd41ec-ddab-4177-a0d9-89c9d847f265",
                                      "eClass": "sysml:FeatureMembership",
                                      "data": {
                                        "elementId": "95a2aa1b-bcc0-442a-b751-42b8fd46d2bf",
                                        "ownedRelatedElement": [
                                          {
                                            "id": "35fc8126-2b44-4263-a269-612d0e5a4384",
                                            "eClass": "sysml:OccurrenceUsage",
                                            "data": {
                                              "declaredName": "exploitedCapabilities",
                                              "elementId": "1ca234f6-8518-4ee6-aba4-808665129a43",
                                              "ownedRelationship": [
                                                {
                                                  "id": "bcd56ff1-cd78-4886-a0cf-5dce0cd50796",
                                                  "eClass": "sysml:FeatureTyping",
                                                  "data": {
                                                    "elementId": "3ddb3095-3ae1-4811-9ae2-0918620b5237",
                                                    "type": "cc83d7c5-52ab-46db-ab50-84d308ed0b3b",
                                                    "typedFeature": "35fc8126-2b44-4263-a269-612d0e5a4384"
                                                  }
                                                },
                                                {
                                                  "id": "4c30ac6d-5e8a-42b1-9404-204773e28f57",
                                                  "eClass": "sysml:OwningMembership",
                                                  "data": {
                                                    "elementId": "551558da-9665-4b1d-8088-528630df1360",
                                                    "ownedRelatedElement": [
                                                      {
                                                        "id": "92462de8-1d89-4b8b-88a9-df221e9f2c3a",
                                                        "eClass": "sysml:MultiplicityRange",
                                                        "data": {
                                                          "elementId": "9d4d130c-cd35-420f-a881-4b8a49dd8d9f",
                                                          "ownedRelationship": [
                                                            {
                                                              "id": "f7ba5c9b-2ef2-4d32-8a2a-2af07e69c40c",
                                                              "eClass": "sysml:OwningMembership",
                                                              "data": {
                                                                "elementId": "e84ddc17-a4f9-4a47-bea0-2b0edfcf7db8",
                                                                "ownedRelatedElement": [
                                                                  {
                                                                    "id": "083addb2-b4c7-40f4-ab6f-a72f406e6875",
                                                                    "eClass": "sysml:LiteralInfinity",
                                                                    "data": {
                                                                      "elementId": "0810a6db-8060-4095-9e3a-f3f4379ef927"
                                                                    }
                                                                  }
                                                                ]
                                                              }
                                                            }
                                                          ]
                                                        }
                                                      }
                                                    ]
                                                  }
                                                }
                                              ]
                                            }
                                          }
                                        ]
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "ad5c6dd4-6f75-4fc8-8890-e7e8798771f8",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "ad5c6dd4-6f75-4fc8-8890-e7e8798771f8",
                            "ownedRelatedElement": [
                              {
                                "id": "b95f95dd-db7d-481c-b311-dd490256c620",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Operational Entity Breakdown",
                                  "declaredShortName": "OEBD",
                                  "elementId": "b95f95dd-db7d-481c-b311-dd490256c620",
                                  "ownedRelationship": [
                                    {
                                      "id": "fdb55a9a-a40c-4af2-af10-9ab1d7fdc42b",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "fdb55a9a-a40c-4af2-af10-9ab1d7fdc42b",
                                        "subclassifier": "b95f95dd-db7d-481c-b311-dd490256c620",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "49f42070-4d60-4cdd-8c56-fae3b6c66ca7",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "49f42070-4d60-4cdd-8c56-fae3b6c66ca7",
                            "ownedRelatedElement": [
                              {
                                "id": "2f4c57c1-c2bf-4bc8-b3bf-4e81f30f104b",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Operational Activity Interaction Blank",
                                  "declaredShortName": "OAIB",
                                  "elementId": "2f4c57c1-c2bf-4bc8-b3bf-4e81f30f104b",
                                  "ownedRelationship": [
                                    {
                                      "id": "9dd43dca-fc68-4152-a02e-6b37234c7d5f",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "9dd43dca-fc68-4152-a02e-6b37234c7d5f",
                                        "subclassifier": "2f4c57c1-c2bf-4bc8-b3bf-4e81f30f104b",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#e1e8729f-a571-520c-b3f8-1b8dcdf5014d"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "19ef0d65-ec41-43b0-8f68-423cf2e93507",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "19ef0d65-ec41-43b0-8f68-423cf2e93507",
                            "ownedRelatedElement": [
                              {
                                "id": "991d97b6-9e01-46e0-89d4-42bd774182f9",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Operational Architecture Blank",
                                  "declaredShortName": "OAB",
                                  "elementId": "991d97b6-9e01-46e0-89d4-42bd774182f9",
                                  "ownedRelationship": [
                                    {
                                      "id": "504c40ee-3209-4563-9074-a9c7dbd59a9d",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "504c40ee-3209-4563-9074-a9c7dbd59a9d",
                                        "subclassifier": "991d97b6-9e01-46e0-89d4-42bd774182f9",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#6518462a-2f51-5276-b95e-69ee5193db38"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "ddb6de68-d784-4f57-8bbc-f06707209b67",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "ddb6de68-d784-4f57-8bbc-f06707209b67",
                            "ownedRelatedElement": [
                              {
                                "id": "c2c09f76-d9c6-426a-bc48-8f34b669a9db",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Operational Activity Breakdown",
                                  "declaredShortName": "OABD",
                                  "elementId": "c2c09f76-d9c6-426a-bc48-8f34b669a9db",
                                  "ownedRelationship": [
                                    {
                                      "id": "7f4408d5-d54e-4f5c-988a-32ab6727149a",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "7f4408d5-d54e-4f5c-988a-32ab6727149a",
                                        "subclassifier": "c2c09f76-d9c6-426a-bc48-8f34b669a9db",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "2305e297-6db4-458c-ab69-f3b51ed003b2",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "2305e297-6db4-458c-ab69-f3b51ed003b2",
                            "ownedRelatedElement": [
                              {
                                "id": "20fdcfa3-0dbf-4d0c-bb0b-df131b3f5257",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Operational Role Blank",
                                  "declaredShortName": "ORB",
                                  "elementId": "20fdcfa3-0dbf-4d0c-bb0b-df131b3f5257",
                                  "ownedRelationship": [
                                    {
                                      "id": "d5fa6188-1ea8-4b43-a8a4-eefd442314bf",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "d5fa6188-1ea8-4b43-a8a4-eefd442314bf",
                                        "subclassifier": "20fdcfa3-0dbf-4d0c-bb0b-df131b3f5257",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "75d3a663-aa8c-4c81-a7d4-e59d66276809",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "75d3a663-aa8c-4c81-a7d4-e59d66276809",
                            "ownedRelatedElement": [
                              {
                                "id": "e6531cc0-2ef6-4bb1-8738-3c097b2870c2",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Entity Scenario",
                                  "declaredShortName": "OES",
                                  "elementId": "e6531cc0-2ef6-4bb1-8738-3c097b2870c2",
                                  "ownedRelationship": [
                                    {
                                      "id": "5d0d976b-4afe-4726-a128-23f948932495",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "5d0d976b-4afe-4726-a128-23f948932495",
                                        "subclassifier": "e6531cc0-2ef6-4bb1-8738-3c097b2870c2",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#281ed88f-e841-582d-8920-34e4d5b88cfe"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "dfc145df-1a0d-4cfc-9442-af46888de20d",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "dfc145df-1a0d-4cfc-9442-af46888de20d",
                            "ownedRelatedElement": [
                              {
                                "id": "62a97e32-6df2-4281-8264-d6955d0a7431",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Activity Scenario",
                                  "declaredShortName": "OAS",
                                  "elementId": "62a97e32-6df2-4281-8264-d6955d0a7431",
                                  "ownedRelationship": [
                                    {
                                      "id": "3dca30b6-848c-4dc1-8e05-aaedf446acf1",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "3dca30b6-848c-4dc1-8e05-aaedf446acf1",
                                        "subclassifier": "62a97e32-6df2-4281-8264-d6955d0a7431",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#281ed88f-e841-582d-8920-34e4d5b88cfe"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "8c60179d-b85a-477c-858a-1f356d2af843",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "8c60179d-b85a-477c-858a-1f356d2af843",
                            "ownedRelatedElement": [
                              {
                                "id": "c0126ca0-64a7-4d1b-9209-c984cb234f4c",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Operational Process Description",
                                  "declaredShortName": "OPD",
                                  "elementId": "c0126ca0-64a7-4d1b-9209-c984cb234f4c",
                                  "ownedRelationship": [
                                    {
                                      "id": "2792081d-ca12-448a-91ad-4f8c08ada87b",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "2792081d-ca12-448a-91ad-4f8c08ada87b",
                                        "subclassifier": "c0126ca0-64a7-4d1b-9209-c984cb234f4c",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#e1e8729f-a571-520c-b3f8-1b8dcdf5014d"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "c449cf7f-0db6-4b8a-ba08-3b2c752652dc",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "c449cf7f-0db6-4b8a-ba08-3b2c752652dc",
                            "ownedRelatedElement": [
                              {
                                "id": "c1fd033a-f4b6-41e6-be48-a16a046b4405",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Operational Capabilities Blank",
                                  "declaredShortName": "OCB",
                                  "elementId": "c1fd033a-f4b6-41e6-be48-a16a046b4405",
                                  "ownedRelationship": [
                                    {
                                      "id": "e7a701ba-2ca4-4282-859f-a9338a0a04f3",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "e7a701ba-2ca4-4282-859f-a9338a0a04f3",
                                        "subclassifier": "c1fd033a-f4b6-41e6-be48-a16a046b4405",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "bb5dc81f-78e6-4c60-9ea0-ee95a07ce01e",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "bb5dc81f-78e6-4c60-9ea0-ee95a07ce01e",
                            "ownedRelatedElement": [
                              {
                                "id": "14b2eed4-c5ee-46f2-a7db-db1ee056a29d",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Contextual Operational Capability",
                                  "declaredShortName": "COC",
                                  "elementId": "14b2eed4-c5ee-46f2-a7db-db1ee056a29d",
                                  "ownedRelationship": [
                                    {
                                      "id": "8d65d1b4-9f1e-4842-b8bf-7338f4ddffd6",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "8d65d1b4-9f1e-4842-b8bf-7338f4ddffd6",
                                        "subclassifier": "14b2eed4-c5ee-46f2-a7db-db1ee056a29d",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "719db046-4a17-405a-b2c8-695db5d376cf",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "719db046-4a17-405a-b2c8-695db5d376cf",
                            "ownedRelatedElement": [
                              {
                                "id": "af664a11-7d5e-4b41-a17b-450c552c5552",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Contextual Mission",
                                  "declaredShortName": "CM",
                                  "elementId": "af664a11-7d5e-4b41-a17b-450c552c5552",
                                  "ownedRelationship": [
                                    {
                                      "id": "02e6a087-e4c3-46b8-8be7-8393739894fa",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "02e6a087-e4c3-46b8-8be7-8393739894fa",
                                        "subclassifier": "af664a11-7d5e-4b41-a17b-450c552c5552",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "853ae0ef-a3ec-4b4d-98b7-caf99390b9ba",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "853ae0ef-a3ec-4b4d-98b7-caf99390b9ba",
                            "ownedRelatedElement": [
                              {
                                "id": "3b55404e-d77d-4a2e-89af-54e704bb1c4f",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Missions Blank",
                                  "declaredShortName": "MB",
                                  "elementId": "3b55404e-d77d-4a2e-89af-54e704bb1c4f",
                                  "ownedRelationship": [
                                    {
                                      "id": "c76267e0-5e01-4d67-8dc4-9be725cac092",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "c76267e0-5e01-4d67-8dc4-9be725cac092",
                                        "subclassifier": "3b55404e-d77d-4a2e-89af-54e704bb1c4f",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "94e28da2-5f63-45cd-86d9-8c7848cb77bb",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "94e28da2-5f63-45cd-86d9-8c7848cb77bb",
                            "ownedRelatedElement": [
                              {
                                "id": "791ec6eb-78bc-41e6-8cf8-062683ec1056",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Contextual Capability",
                                  "declaredShortName": "CC",
                                  "elementId": "791ec6eb-78bc-41e6-8cf8-062683ec1056",
                                  "ownedRelationship": [
                                    {
                                      "id": "9b90a99f-d069-43bc-bc5e-7095eab154e3",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "9b90a99f-d069-43bc-bc5e-7095eab154e3",
                                        "subclassifier": "791ec6eb-78bc-41e6-8cf8-062683ec1056",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "a030d6e4-8b02-49b6-850f-68a965efd97e",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "a030d6e4-8b02-49b6-850f-68a965efd97e",
                            "ownedRelatedElement": [
                              {
                                "id": "d13f9a07-e88e-4054-8b2a-b0aafb86d5f7",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Missions Capabilities Blank",
                                  "declaredShortName": "MCB",
                                  "elementId": "d13f9a07-e88e-4054-8b2a-b0aafb86d5f7",
                                  "ownedRelationship": [
                                    {
                                      "id": "44a06795-a95b-4cb1-bb66-5263864d06d4",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "44a06795-a95b-4cb1-bb66-5263864d06d4",
                                        "subclassifier": "d13f9a07-e88e-4054-8b2a-b0aafb86d5f7",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "c2e3dc4d-91e9-4748-af7e-72ff9c1eec5a",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "c2e3dc4d-91e9-4748-af7e-72ff9c1eec5a",
                            "ownedRelatedElement": [
                              {
                                "id": "d08566c9-8c69-48fa-9d9f-9d827ef4e353",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "System Function Breakdown",
                                  "declaredShortName": "SFBD",
                                  "elementId": "d08566c9-8c69-48fa-9d9f-9d827ef4e353",
                                  "ownedRelationship": [
                                    {
                                      "id": "3263d357-a824-4dba-9567-5c83f0fb63ce",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "3263d357-a824-4dba-9567-5c83f0fb63ce",
                                        "subclassifier": "d08566c9-8c69-48fa-9d9f-9d827ef4e353",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "885a33ea-ee5b-47ef-8d09-f8456dfc2c02",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "885a33ea-ee5b-47ef-8d09-f8456dfc2c02",
                            "ownedRelatedElement": [
                              {
                                "id": "6c170fb8-3517-46d6-b314-64511baa60b8",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "System Data Flow Blank",
                                  "declaredShortName": "SDFB",
                                  "elementId": "6c170fb8-3517-46d6-b314-64511baa60b8",
                                  "ownedRelationship": [
                                    {
                                      "id": "8ee22ee3-83e6-44d5-9aad-ff8196d73810",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "8ee22ee3-83e6-44d5-9aad-ff8196d73810",
                                        "subclassifier": "6c170fb8-3517-46d6-b314-64511baa60b8",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#e1e8729f-a571-520c-b3f8-1b8dcdf5014d"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "cd44788e-32c5-4e3f-80b1-f2f4a9d0ef02",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "cd44788e-32c5-4e3f-80b1-f2f4a9d0ef02",
                            "ownedRelatedElement": [
                              {
                                "id": "5fd9352e-264e-4700-aad3-2081d44db788",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "System Architecture Blank",
                                  "declaredShortName": "SAB",
                                  "elementId": "5fd9352e-264e-4700-aad3-2081d44db788",
                                  "ownedRelationship": [
                                    {
                                      "id": "644ba5dd-8fd7-4258-abce-1ee3e3dc0b1a",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "644ba5dd-8fd7-4258-abce-1ee3e3dc0b1a",
                                        "subclassifier": "5fd9352e-264e-4700-aad3-2081d44db788",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#6518462a-2f51-5276-b95e-69ee5193db38"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "aba4b15c-4dbf-4212-884e-8a644a23146c",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "aba4b15c-4dbf-4212-884e-8a644a23146c",
                            "ownedRelatedElement": [
                              {
                                "id": "3f5dda02-011f-4a45-a808-aa50d2613e4e",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Contextual System Actors",
                                  "declaredShortName": "CSA",
                                  "elementId": "3f5dda02-011f-4a45-a808-aa50d2613e4e",
                                  "ownedRelationship": [
                                    {
                                      "id": "ad8cb7b2-f75a-4cc8-88c6-ee016589d08b",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "ad8cb7b2-f75a-4cc8-88c6-ee016589d08b",
                                        "subclassifier": "3f5dda02-011f-4a45-a808-aa50d2613e4e",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "32a27792-8c05-4c7d-9268-38d5337f7bb9",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "32a27792-8c05-4c7d-9268-38d5337f7bb9",
                            "ownedRelatedElement": [
                              {
                                "id": "33031a1c-5c18-48f3-944f-894f224dee0c",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Logical Component Breakdown",
                                  "declaredShortName": "LCBD",
                                  "elementId": "33031a1c-5c18-48f3-944f-894f224dee0c",
                                  "ownedRelationship": [
                                    {
                                      "id": "86726da3-a29d-49ce-89c1-23f838b57eab",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "86726da3-a29d-49ce-89c1-23f838b57eab",
                                        "subclassifier": "33031a1c-5c18-48f3-944f-894f224dee0c",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "a4949aa4-de8d-42fa-9910-ec16cb028a15",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "a4949aa4-de8d-42fa-9910-ec16cb028a15",
                            "ownedRelatedElement": [
                              {
                                "id": "65ec0e51-f2c3-4c57-895b-292d889da73b",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Logical Function Breakdown",
                                  "declaredShortName": "LFBD",
                                  "elementId": "65ec0e51-f2c3-4c57-895b-292d889da73b",
                                  "ownedRelationship": [
                                    {
                                      "id": "82bb3dd2-5ce9-472b-88c2-94f4e3ccd418",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "82bb3dd2-5ce9-472b-88c2-94f4e3ccd418",
                                        "subclassifier": "65ec0e51-f2c3-4c57-895b-292d889da73b",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "af30b694-2317-445e-8a64-6883e19d4cd0",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "af30b694-2317-445e-8a64-6883e19d4cd0",
                            "ownedRelatedElement": [
                              {
                                "id": "ed1a9a8b-8e80-4598-a1ce-bf12e7554792",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Logical Data Flow Blank",
                                  "declaredShortName": "LDFB",
                                  "elementId": "ed1a9a8b-8e80-4598-a1ce-bf12e7554792",
                                  "ownedRelationship": [
                                    {
                                      "id": "bc6cfb55-8f27-4058-88a8-df1420324436",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "bc6cfb55-8f27-4058-88a8-df1420324436",
                                        "subclassifier": "ed1a9a8b-8e80-4598-a1ce-bf12e7554792",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#e1e8729f-a571-520c-b3f8-1b8dcdf5014d"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "4b7a5d82-1391-491c-af50-d855d16dd0c1",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "4b7a5d82-1391-491c-af50-d855d16dd0c1",
                            "ownedRelatedElement": [
                              {
                                "id": "4d5d3799-00e8-47bc-8a32-124062f9a341",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Logical Architecture Blank",
                                  "declaredShortName": "LAB",
                                  "elementId": "4d5d3799-00e8-47bc-8a32-124062f9a341",
                                  "ownedRelationship": [
                                    {
                                      "id": "61842728-6e62-4f52-9519-d3f944849d8c",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "61842728-6e62-4f52-9519-d3f944849d8c",
                                        "subclassifier": "4d5d3799-00e8-47bc-8a32-124062f9a341",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#6518462a-2f51-5276-b95e-69ee5193db38"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "9a285113-878b-4daa-a8d7-12fa13a83a63",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "9a285113-878b-4daa-a8d7-12fa13a83a63",
                            "ownedRelatedElement": [
                              {
                                "id": "87593b2a-efe9-48b4-8514-17ca46069352",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Capability Realization Refinement",
                                  "declaredShortName": "CRR",
                                  "elementId": "87593b2a-efe9-48b4-8514-17ca46069352",
                                  "ownedRelationship": [
                                    {
                                      "id": "c59ce66c-8863-4e9f-9880-0b836f9f5915",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "c59ce66c-8863-4e9f-9880-0b836f9f5915",
                                        "subclassifier": "87593b2a-efe9-48b4-8514-17ca46069352",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "ba9589c0-abe5-483a-8125-d4a22d86c18b",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "ba9589c0-abe5-483a-8125-d4a22d86c18b",
                            "ownedRelatedElement": [
                              {
                                "id": "3f96a400-e716-478a-b268-fec6ebef4fc5",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Physical Function Breakdown",
                                  "declaredShortName": "PFBD",
                                  "elementId": "3f96a400-e716-478a-b268-fec6ebef4fc5",
                                  "ownedRelationship": [
                                    {
                                      "id": "3f1fd350-7699-4440-b0d8-a737bd2c6030",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "3f1fd350-7699-4440-b0d8-a737bd2c6030",
                                        "subclassifier": "3f96a400-e716-478a-b268-fec6ebef4fc5",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "6617771e-08bf-4116-b134-559dec1f3bb0",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "6617771e-08bf-4116-b134-559dec1f3bb0",
                            "ownedRelatedElement": [
                              {
                                "id": "ce7bf18a-9517-40d3-b7bc-70f06769b43d",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Physical Data Flow Blank",
                                  "declaredShortName": "PDFB",
                                  "elementId": "ce7bf18a-9517-40d3-b7bc-70f06769b43d",
                                  "ownedRelationship": [
                                    {
                                      "id": "9f0bc5aa-fffc-4e4c-8598-07092a4ae188",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "9f0bc5aa-fffc-4e4c-8598-07092a4ae188",
                                        "subclassifier": "ce7bf18a-9517-40d3-b7bc-70f06769b43d",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#e1e8729f-a571-520c-b3f8-1b8dcdf5014d"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "65aceb61-a11f-4903-bc9a-de676adc7fb0",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "65aceb61-a11f-4903-bc9a-de676adc7fb0",
                            "ownedRelatedElement": [
                              {
                                "id": "87dd2b9e-256f-4dfd-a057-bd97b2d7c520",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Physical Component Breakdown",
                                  "declaredShortName": "PCBD",
                                  "elementId": "87dd2b9e-256f-4dfd-a057-bd97b2d7c520",
                                  "ownedRelationship": [
                                    {
                                      "id": "b6a27d5e-9cdb-4983-a4ed-37724ba79e89",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "b6a27d5e-9cdb-4983-a4ed-37724ba79e89",
                                        "subclassifier": "87dd2b9e-256f-4dfd-a057-bd97b2d7c520",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "1f4d0d35-8a06-48fe-bb93-f42a2bea99be",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "1f4d0d35-8a06-48fe-bb93-f42a2bea99be",
                            "ownedRelatedElement": [
                              {
                                "id": "1308e582-792c-4833-9aff-1b571f181a89",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Physical Architecture Blank",
                                  "declaredShortName": "PAB",
                                  "elementId": "1308e582-792c-4833-9aff-1b571f181a89",
                                  "ownedRelationship": [
                                    {
                                      "id": "6551759b-02b0-4b18-a38d-d1a54a35f6f7",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "6551759b-02b0-4b18-a38d-d1a54a35f6f7",
                                        "subclassifier": "1308e582-792c-4833-9aff-1b571f181a89",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#6518462a-2f51-5276-b95e-69ee5193db38"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "19763676-9855-4cb4-ba93-f531f98d15b7",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "19763676-9855-4cb4-ba93-f531f98d15b7",
                            "ownedRelatedElement": [
                              {
                                "id": "e311b98c-c909-402f-9ee6-825a07bfb681",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Physical Path Description",
                                  "declaredShortName": "PPD",
                                  "elementId": "e311b98c-c909-402f-9ee6-825a07bfb681",
                                  "ownedRelationship": [
                                    {
                                      "id": "289c8b28-1cfe-405e-a422-73d7f0ffa356",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "289c8b28-1cfe-405e-a422-73d7f0ffa356",
                                        "subclassifier": "e311b98c-c909-402f-9ee6-825a07bfb681",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#6518462a-2f51-5276-b95e-69ee5193db38"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "5dc9e0bb-78af-45ee-8d80-5298ac503356",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "5dc9e0bb-78af-45ee-8d80-5298ac503356",
                            "ownedRelatedElement": [
                              {
                                "id": "d96d3836-3d7a-462f-923b-c4a295b5c3da",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "EPBS Architecture Blank",
                                  "declaredShortName": "EAB",
                                  "elementId": "d96d3836-3d7a-462f-923b-c4a295b5c3da",
                                  "ownedRelationship": [
                                    {
                                      "id": "bb4aa724-0cb8-4dd6-9fb6-a086e32dc403",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "bb4aa724-0cb8-4dd6-9fb6-a086e32dc403",
                                        "subclassifier": "d96d3836-3d7a-462f-923b-c4a295b5c3da",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#6518462a-2f51-5276-b95e-69ee5193db38"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "dda49a8f-a77b-4a72-b46b-9d757305a89c",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "dda49a8f-a77b-4a72-b46b-9d757305a89c",
                            "ownedRelatedElement": [
                              {
                                "id": "75f998fe-2877-4376-b41c-ebc15580d712",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Configuration Items Breakdown",
                                  "declaredShortName": "CIBD",
                                  "elementId": "75f998fe-2877-4376-b41c-ebc15580d712",
                                  "ownedRelationship": [
                                    {
                                      "id": "bc77ad98-ff52-4d2d-93d2-b1748229b851",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "bc77ad98-ff52-4d2d-93d2-b1748229b851",
                                        "subclassifier": "75f998fe-2877-4376-b41c-ebc15580d712",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "5462fe72-e4d0-40e8-ad2c-82daeed656bf",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "5462fe72-e4d0-40e8-ad2c-82daeed656bf",
                            "ownedRelatedElement": [
                              {
                                "id": "30323b38-339d-4d31-8cca-be07e0db624b",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Mode State Machine",
                                  "declaredShortName": "MSM",
                                  "elementId": "30323b38-339d-4d31-8cca-be07e0db624b",
                                  "ownedRelationship": [
                                    {
                                      "id": "3d4b9cca-bc31-4734-85c5-f5a5553ee8b6",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "3d4b9cca-bc31-4734-85c5-f5a5553ee8b6",
                                        "subclassifier": "30323b38-339d-4d31-8cca-be07e0db624b",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#073ba87b-4f0a-5a2e-8ce5-71f9dc645098"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "82995d0b-d465-42bc-8e03-57faba0ea887",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "82995d0b-d465-42bc-8e03-57faba0ea887",
                            "ownedRelatedElement": [
                              {
                                "id": "7c22d2cb-b956-4853-9ba2-02301093652b",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Class Diagram Blank",
                                  "declaredShortName": "CDB",
                                  "elementId": "7c22d2cb-b956-4853-9ba2-02301093652b",
                                  "ownedRelationship": [
                                    {
                                      "id": "82b8532a-6047-4d34-ae79-d7ede4a650fd",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "82b8532a-6047-4d34-ae79-d7ede4a650fd",
                                        "subclassifier": "7c22d2cb-b956-4853-9ba2-02301093652b",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "5c146aa7-9b9c-4f22-a1cd-d56d0b452e0e",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "5c146aa7-9b9c-4f22-a1cd-d56d0b452e0e",
                            "ownedRelatedElement": [
                              {
                                "id": "5c79c1d1-4288-4294-a434-19f73c544a90",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Capella Architecture",
                                  "declaredShortName": "CA",
                                  "elementId": "5c79c1d1-4288-4294-a434-19f73c544a90",
                                  "ownedRelationship": [
                                    {
                                      "id": "77c6d44e-4370-480d-bb78-f11344158261",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "77c6d44e-4370-480d-bb78-f11344158261",
                                        "subclassifier": "5c79c1d1-4288-4294-a434-19f73c544a90",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "564fb71e-a938-41a6-9684-a6e126ae4100",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "564fb71e-a938-41a6-9684-a6e126ae4100",
                            "ownedRelatedElement": [
                              {
                                "id": "8eaa8fd5-2c76-49a6-99e0-a5b9f7b78253",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Interfaces Diagram Blank",
                                  "declaredShortName": "IDB",
                                  "elementId": "8eaa8fd5-2c76-49a6-99e0-a5b9f7b78253",
                                  "ownedRelationship": [
                                    {
                                      "id": "5813f0e0-d0e3-4574-9e3d-6af26153eb58",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "5813f0e0-d0e3-4574-9e3d-6af26153eb58",
                                        "subclassifier": "8eaa8fd5-2c76-49a6-99e0-a5b9f7b78253",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "c528e278-86d0-4341-9aed-80bb78da9841",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "c528e278-86d0-4341-9aed-80bb78da9841",
                            "ownedRelatedElement": [
                              {
                                "id": "a228c988-ed9d-4c94-81dc-9fa00e3434c1",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Interface Diagram",
                                  "declaredShortName": "ID",
                                  "elementId": "a228c988-ed9d-4c94-81dc-9fa00e3434c1",
                                  "ownedRelationship": [
                                    {
                                      "id": "992f87de-ca8e-4cc6-97e2-5ae84529032f",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "992f87de-ca8e-4cc6-97e2-5ae84529032f",
                                        "subclassifier": "a228c988-ed9d-4c94-81dc-9fa00e3434c1",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "2b6af7c7-6540-495f-a12a-e5eaba4fc089",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "2b6af7c7-6540-495f-a12a-e5eaba4fc089",
                            "ownedRelatedElement": [
                              {
                                "id": "05367c95-2803-4172-a866-20d50c50266f",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Contextual Component Detailed Interfaces",
                                  "declaredShortName": "CDI",
                                  "elementId": "05367c95-2803-4172-a866-20d50c50266f",
                                  "ownedRelationship": [
                                    {
                                      "id": "2686ad89-a374-4595-8aae-8f94221d3f67",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "2686ad89-a374-4595-8aae-8f94221d3f67",
                                        "subclassifier": "05367c95-2803-4172-a866-20d50c50266f",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "83bdcf10-2577-4669-9425-1cb2be947ac6",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "83bdcf10-2577-4669-9425-1cb2be947ac6",
                            "ownedRelatedElement": [
                              {
                                "id": "9adcec40-af2b-47b6-a668-a28508ed865b",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Contextual Component External Interfaces",
                                  "declaredShortName": "CEI",
                                  "elementId": "9adcec40-af2b-47b6-a668-a28508ed865b",
                                  "ownedRelationship": [
                                    {
                                      "id": "0d988762-2304-42c5-90ed-2ae4ea12a586",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "0d988762-2304-42c5-90ed-2ae4ea12a586",
                                        "subclassifier": "9adcec40-af2b-47b6-a668-a28508ed865b",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "136b9e0c-6df5-4392-860b-23aa36dc6f94",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "136b9e0c-6df5-4392-860b-23aa36dc6f94",
                            "ownedRelatedElement": [
                              {
                                "id": "0e0e4158-0cad-489e-b594-7dc330259bdb",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Contextual Component Internal Interfaces",
                                  "declaredShortName": "CII",
                                  "elementId": "0e0e4158-0cad-489e-b594-7dc330259bdb",
                                  "ownedRelationship": [
                                    {
                                      "id": "854375d1-f36f-4f7d-b128-5e66854114cf",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "854375d1-f36f-4f7d-b128-5e66854114cf",
                                        "subclassifier": "0e0e4158-0cad-489e-b594-7dc330259bdb",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "3fe5ed7b-169b-4064-81bd-17fb256a1561",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "3fe5ed7b-169b-4064-81bd-17fb256a1561",
                            "ownedRelatedElement": [
                              {
                                "id": "c87d4a0d-f2ae-4822-a72f-d1796814926d",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Capability Realization Blank",
                                  "declaredShortName": "CRB",
                                  "elementId": "c87d4a0d-f2ae-4822-a72f-d1796814926d",
                                  "ownedRelationship": [
                                    {
                                      "id": "70526c32-2c72-4fdd-954a-36a752670729",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "70526c32-2c72-4fdd-954a-36a752670729",
                                        "subclassifier": "c87d4a0d-f2ae-4822-a72f-d1796814926d",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "2e9ce067-d89b-41de-afc0-cba81d4e9ee9",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "2e9ce067-d89b-41de-afc0-cba81d4e9ee9",
                            "ownedRelatedElement": [
                              {
                                "id": "8f98c812-e997-4672-96da-ef54ca4e6352",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Contextual Capability Realization Involvement",
                                  "declaredShortName": "CRI",
                                  "elementId": "8f98c812-e997-4672-96da-ef54ca4e6352",
                                  "ownedRelationship": [
                                    {
                                      "id": "fd1f747f-4b1d-451f-a101-b0bc73d3f0b1",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "fd1f747f-4b1d-451f-a101-b0bc73d3f0b1",
                                        "subclassifier": "8f98c812-e997-4672-96da-ef54ca4e6352",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "1ca5268a-dd3a-4567-8447-dfac4b6cb8c4",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "1ca5268a-dd3a-4567-8447-dfac4b6cb8c4",
                            "ownedRelatedElement": [
                              {
                                "id": "ed6c4d7d-0ad1-45ac-bf28-9cbb09eb7b24",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Package Dependencies",
                                  "declaredShortName": "PD",
                                  "elementId": "ed6c4d7d-0ad1-45ac-bf28-9cbb09eb7b24",
                                  "ownedRelationship": [
                                    {
                                      "id": "ede54573-62f6-4976-a27c-bcb44fa3e1b5",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "ede54573-62f6-4976-a27c-bcb44fa3e1b5",
                                        "subclassifier": "ed6c4d7d-0ad1-45ac-bf28-9cbb09eb7b24",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#03904fdf-d6f2-57b1-92d5-95d36b8208dc"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "94910e8d-9a58-44b1-8676-30a93a00b7a3",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "94910e8d-9a58-44b1-8676-30a93a00b7a3",
                            "ownedRelatedElement": [
                              {
                                "id": "a0a7bcfa-fccd-483a-955a-0fb2e8a67fbe",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Interface Scenario",
                                  "declaredShortName": "IS",
                                  "elementId": "a0a7bcfa-fccd-483a-955a-0fb2e8a67fbe",
                                  "ownedRelationship": [
                                    {
                                      "id": "1694b328-0135-4a0c-9667-c33a514ada3f",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "1694b328-0135-4a0c-9667-c33a514ada3f",
                                        "subclassifier": "a0a7bcfa-fccd-483a-955a-0fb2e8a67fbe",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#281ed88f-e841-582d-8920-34e4d5b88cfe"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "637ac02b-e1f2-4f27-b54a-fcbedf101eee",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "637ac02b-e1f2-4f27-b54a-fcbedf101eee",
                            "ownedRelatedElement": [
                              {
                                "id": "bc74144d-1a0e-4f6e-9f21-0a7b421d171d",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Exchange Scenario",
                                  "declaredShortName": "ES",
                                  "elementId": "bc74144d-1a0e-4f6e-9f21-0a7b421d171d",
                                  "ownedRelationship": [
                                    {
                                      "id": "1f6a6c76-f9a6-4da0-81d8-8cfad7e34e7e",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "1f6a6c76-f9a6-4da0-81d8-8cfad7e34e7e",
                                        "subclassifier": "bc74144d-1a0e-4f6e-9f21-0a7b421d171d",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#281ed88f-e841-582d-8920-34e4d5b88cfe"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "cdcb35e2-8aa7-418f-ba05-dcb9504669f1",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "cdcb35e2-8aa7-418f-ba05-dcb9504669f1",
                            "ownedRelatedElement": [
                              {
                                "id": "1dab6e79-7b24-4cd1-82cc-117771552542",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Function Scenario",
                                  "declaredShortName": "FS",
                                  "elementId": "1dab6e79-7b24-4cd1-82cc-117771552542",
                                  "ownedRelationship": [
                                    {
                                      "id": "69099ee7-b4d7-4a4b-9daa-16c65cb436be",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "69099ee7-b4d7-4a4b-9daa-16c65cb436be",
                                        "subclassifier": "1dab6e79-7b24-4cd1-82cc-117771552542",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#281ed88f-e841-582d-8920-34e4d5b88cfe"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "16ab0893-0823-414d-bca6-55a874011362",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "16ab0893-0823-414d-bca6-55a874011362",
                            "ownedRelatedElement": [
                              {
                                "id": "4947a7cb-c5b1-4307-baf8-d7692cdc8203",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Functional Chain Description",
                                  "declaredShortName": "FCD",
                                  "elementId": "4947a7cb-c5b1-4307-baf8-d7692cdc8203",
                                  "ownedRelationship": [
                                    {
                                      "id": "10bffea9-60a2-41ab-af70-2cd498761c3e",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "10bffea9-60a2-41ab-af70-2cd498761c3e",
                                        "subclassifier": "4947a7cb-c5b1-4307-baf8-d7692cdc8203",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#e1e8729f-a571-520c-b3f8-1b8dcdf5014d"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "id": "4459eef1-a2e7-4301-ae0c-692358807747",
                          "eClass": "sysml:OwningMembership",
                          "data": {
                            "elementId": "4459eef1-a2e7-4301-ae0c-692358807747",
                            "ownedRelatedElement": [
                              {
                                "id": "e595517a-4a20-48b8-a299-b476a84d3485",
                                "eClass": "sysml:ViewDefinition",
                                "data": {
                                  "declaredName": "Matrix",
                                  "elementId": "e595517a-4a20-48b8-a299-b476a84d3485",
                                  "ownedRelationship": [
                                    {
                                      "id": "a7b87bde-d45d-4430-93f5-f79c56d40319",
                                      "eClass": "sysml:Subclassification",
                                      "data": {
                                        "elementId": "a7b87bde-d45d-4430-93f5-f79c56d40319",
                                        "subclassifier": "e595517a-4a20-48b8-a299-b476a84d3485",
                                        "superclassifier": "sysml:ViewDefinition sysmllibrary:///faf517ae-dbcd-30a4-b3b9-3d9cb3bbf5c1#47a16619-58c3-5bd2-a167-3a05c8af5b6a"
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        }
                      ]
                    }
                  }
                ]
              }
            }
          ]
        }
      }
    ]
  }
  $$,
  '2026-07-27 08:39:20.013894+00',
  '2026-07-27 08:39:20.013894+00',
  true);

INSERT INTO library (
  namespace,
  name,
  version,
  semantic_data_id,
  description,
  created_on,
  last_modified_on
) VALUES (
  'capella',
  'arcadia',
  '0.1.0',
  '416929fe-88f3-44a3-9a7b-649ac2e260f9',
  'SysMLv2 implementation of the Arcadia library',
  '2026-07-27 08:39:20.218905+00',
  '2026-07-27 08:39:20.218905+00'
);
