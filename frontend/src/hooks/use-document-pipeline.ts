import { useMemo } from 'react';
import { useQuery } from '@tanstack/react-query';
import { documentPipelineService } from '@/services/document-pipeline.service';
import type {
  AutoFilingStatus,
  OcrStatus,
  UUID,
  VerificationStatus,
} from '@/types/api';
import type {
  PipelineStep,
  StepState,
} from '@/components/shared/step-progress';

// Poll aggressively while work is active so the progress bar stays smooth,
// then stop entirely once we hit a terminal state.
const OCR_POLL_MS = 1000;
const FILING_POLL_MS = 1500;
const IDLE_POLL_MS = false as const;

function ocrStepState(s?: OcrStatus): StepState {
  if (!s) return 'idle';
  if (s === 'COMPLETED') return 'done';
  if (s === 'FAILED') return 'failed';
  if (s === 'PROCESSING') return 'active';
  return 'active'; // PENDING
}

function verifyStepState(
  ocr?: OcrStatus,
  v?: VerificationStatus,
): StepState {
  if (v === 'VERIFIED') return 'done';
  if (v === 'REJECTED') return 'failed';
  if (ocr === 'COMPLETED') return 'active';
  return 'idle';
}

function filingStepState(
  v?: VerificationStatus,
  f?: AutoFilingStatus,
): StepState {
  if (f === 'FILED') return 'done';
  if (f === 'FAILED') return 'failed';
  if (f === 'IN_PROGRESS') return 'active';
  if (v === 'VERIFIED') return 'active';
  return 'idle';
}

export function useDocumentPipeline(documentId?: UUID) {
  const enabled = !!documentId;

  const documentQuery = useQuery({
    enabled,
    queryKey: ['document', documentId],
    queryFn: () => documentPipelineService.get(documentId!),
  });

  const ocrQuery = useQuery({
    enabled,
    queryKey: ['document', documentId, 'ocr-status'],
    queryFn: () => documentPipelineService.ocrStatus(documentId!),
    refetchInterval: (q) => {
      const s = q.state.data?.status;
      return s === 'COMPLETED' || s === 'FAILED' ? IDLE_POLL_MS : OCR_POLL_MS;
    },
  });

  const ocrDone = ocrQuery.data?.status === 'COMPLETED';

  const extractedQuery = useQuery({
    enabled: enabled && ocrDone,
    queryKey: ['document', documentId, 'extracted'],
    queryFn: () => documentPipelineService.extractedData(documentId!),
  });

  const verified =
    extractedQuery.data?.verificationStatus === 'VERIFIED';

  const filingQuery = useQuery({
    enabled: enabled && verified,
    queryKey: ['document', documentId, 'filing-status'],
    queryFn: () => documentPipelineService.filingStatus(documentId!),
    refetchInterval: (q) => {
      const s = q.state.data?.status;
      return s === 'FILED' || s === 'FAILED' ? IDLE_POLL_MS : FILING_POLL_MS;
    },
  });

  const steps: PipelineStep[] = useMemo(() => {
    const doc = documentQuery.data;
    const ocr = ocrQuery.data;
    const ext = extractedQuery.data;
    const filing = filingQuery.data;

    return [
      {
        key: 'upload',
        label: 'Upload',
        state: (doc ? 'done' : 'active') as StepState,
        hint: doc?.originalFilename,
      },
      {
        key: 'ocr',
        label: 'OCR',
        state: ocrStepState(ocr?.status),
        hint:
          ocr?.status === 'PROCESSING'
            ? `Scanning (${ocr.progress ?? 0}%)`
            : ocr?.status === 'COMPLETED'
              ? 'Data extracted'
              : ocr?.status === 'FAILED'
                ? 'OCR failed'
                : 'Queued',
      },
      {
        key: 'verify',
        label: 'Verify',
        state: verifyStepState(ocr?.status, ext?.verificationStatus),
        hint:
          ext?.verificationStatus === 'VERIFIED'
            ? 'Reviewed & signed off'
            : ocr?.status === 'COMPLETED'
              ? 'Awaiting review'
              : undefined,
      },
      {
        key: 'filing',
        label: 'Filing',
        state: filingStepState(ext?.verificationStatus, filing?.status),
        hint:
          filing?.status === 'FILED'
            ? 'Submitted to gateway'
            : filing?.status === 'IN_PROGRESS'
              ? 'Submitting…'
              : filing?.status === 'FAILED'
                ? filing.errorMessage ?? 'Filing failed'
                : undefined,
      },
      {
        key: 'done',
        label: 'Done',
        state:
          filing?.status === 'FILED'
            ? 'done'
            : filing?.status === 'FAILED'
              ? 'failed'
              : 'idle',
        hint:
          filing?.acknowledgementId &&
          `Ack: ${filing.acknowledgementId.slice(0, 10)}…`,
      },
    ];
  }, [
    documentQuery.data,
    ocrQuery.data,
    extractedQuery.data,
    filingQuery.data,
  ]);

  return {
    documentQuery,
    ocrQuery,
    extractedQuery,
    filingQuery,
    steps,
    // Convenience flags
    ocrDone,
    verified,
    filed: filingQuery.data?.status === 'FILED',
    isLoading:
      documentQuery.isLoading ||
      (enabled && ocrQuery.isLoading && !ocrQuery.data),
  };
}
