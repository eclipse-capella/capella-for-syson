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
import { gql, useMutation } from '@apollo/client';
import { useMultiToast, useSelection } from '@eclipse-sirius/sirius-components-core';
import Add from '@mui/icons-material/Add';
import Box from '@mui/material/Box';
import Chip from '@mui/material/Chip';
import Divider from '@mui/material/Divider';
import Card from '@mui/material/Card';
import CardContent from '@mui/material/CardContent';
import List from '@mui/material/List';
import ListItemButton from '@mui/material/ListItemButton';
import ListItemText from '@mui/material/ListItemText';
import Typography from '@mui/material/Typography';
import { useEffect } from 'react';
import { makeStyles } from 'tss-react/mui';
import {
  CapellaNewRepresentationAreaProps,
  GQLCreateRepresentationData,
  GQLCreateRepresentationInput,
  GQLCreateRepresentationVariables,
  GQLErrorPayload,
} from './CapellaNewRepresentationArea.types';

const useNewRepresentationAreaStyles = makeStyles()((theme) => ({
  perspectives: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(min(100%, 280px), 1fr))',
    gap: theme.spacing(2),
    marginTop: theme.spacing(2),
  },
  perspectiveHeader: {
    display: 'flex',
    alignItems: 'center',
    gap: theme.spacing(1.5),
    padding: theme.spacing(2),
  },
  item: {
    gap: theme.spacing(1.5),
    padding: theme.spacing(1, 2),
  },
  diagramCode: {
    minWidth: theme.spacing(5),
  },
}));

const perspectives = [
  {
    id: 'OA',
    label: 'Operational Analysis',
    diagrams: [
      { id: 'OCB', label: 'Operational Capability Blank' },
      { id: 'OABD', label: 'Operational Activity Break Down' },
      { id: 'OAIB', label: 'Operational Activity Interaction Blank' },
      { id: 'OAB', label: 'Operational Analysis Blank' },
    ],
  },
  {
    id: 'SA',
    label: 'System Analysis',
    diagrams: [
      { id: 'MCB', label: 'Missions Capabilities Blank' },
      { id: 'SFBD', label: 'System Function Break Down' },
      { id: 'SDFB', label: 'System Data Flow Blank' },
      { id: 'SAB', label: 'System Analysis Blank' },
    ],
  },
  {
    id: 'LA',
    label: 'Logical Architecture',
    diagrams: [{ id: 'LAB', label: 'Logical Architecture Blank' }],
  },
  {
    id: 'PA',
    label: 'Physical Architecture',
    diagrams: [{ id: 'PAB', label: 'Physical Architecture Blank' }],
  },
];

const createCapellaRepresentationMutation = gql`
  mutation createCapellaRepresentation($input: CreateCapellaRepresentationInput!) {
    createCapellaRepresentation(input: $input) {
      __typename
      ... on CreateRepresentationSuccessPayload {
        representation {
          id
          label
          kind
          __typename
        }
      }
      ... on ErrorPayload {
        messages {
          body
          level
        }
      }
    }
  }
`;

const isErrorPayload = (payload): payload is GQLErrorPayload => payload.__typename === 'ErrorPayload';

export const CapellaNewRepresentationArea = ({ editingContextId, readOnly }: CapellaNewRepresentationAreaProps) => {
  const { classes } = useNewRepresentationAreaStyles();
  const { setSelection } = useSelection();

  const { addMessages, addErrorMessage } = useMultiToast();

  // Representation creation
  const [createRepresentation, { loading, data, error }] = useMutation<
    GQLCreateRepresentationData,
    GQLCreateRepresentationVariables
  >(createCapellaRepresentationMutation);

  useEffect(() => {
    if (!loading) {
      if (error) {
        addErrorMessage('An unexpected error has occurred, please refresh the page');
      }
      if (data) {
        const { createCapellaRepresentation } = data;
        if (createCapellaRepresentation.representation) {
          const { id } = createCapellaRepresentation.representation;
          setSelection({ entries: [{ id }] });
        }
        if (isErrorPayload(createCapellaRepresentation)) {
          addMessages(createCapellaRepresentation.messages);
        }
      }
    }
  }, [loading, error, data]);

  const onCreateRepresentation = (representationDescriptionId: string) => {
    const input: GQLCreateRepresentationInput = {
      id: crypto.randomUUID(),
      editingContextId,
      representationDescriptionId,
    };
    createRepresentation({ variables: { input } });
  };

  return (
    <Card>
      <CardContent>
        <Typography variant="h6" component="h2">
          Create a new Representation
        </Typography>
        {readOnly ? (
          <Typography variant="body2" color="text.secondary">
            Diagram creation is unavailable in read-only mode.
          </Typography>
        ) : null}
        {readOnly ? null : (
          <Box className={classes.perspectives}>
            {perspectives.map((perspective) => (
              <Card
                component="section"
                variant="outlined"
                aria-labelledby={`perspective-${perspective.id}`}
                key={perspective.id}>
                <Box className={classes.perspectiveHeader}>
                  <Chip label={perspective.id} size="small" variant="outlined" />
                  <Typography variant="subtitle1" component="h3" id={`perspective-${perspective.id}`}>
                    {perspective.label}
                  </Typography>
                </Box>
                <Divider />
                {perspective.diagrams.length === 0 ? (
                  <Box padding={2}>
                    <Typography variant="body2" color="text.secondary">
                      No diagrams available yet
                    </Typography>
                  </Box>
                ) : (
                  <List dense aria-label={`${perspective.label} diagrams`}>
                    {perspective.diagrams.map((diagram) => (
                      <ListItemButton
                        className={classes.item}
                        key={diagram.id}
                        data-testid={`${diagram.id.toLowerCase()}-representation`}
                        disabled={loading}
                        onClick={() => onCreateRepresentation(diagram.id)}>
                        <Typography variant="subtitle2" className={classes.diagramCode}>
                          {diagram.id}
                        </Typography>
                        <ListItemText primary={diagram.label} />
                        <Add fontSize="small" color="action" />
                      </ListItemButton>
                    ))}
                  </List>
                )}
              </Card>
            ))}
          </Box>
        )}
      </CardContent>
    </Card>
  );
};
