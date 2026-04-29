export type UUID = string;
export type ISODate = string;
export type LocalDate = string;

export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data?: T;
  errors?: unknown;
  timestamp?: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface Pageable {
  page?: number;
  size?: number;
  sort?: string;
}

// ───── Enums ─────
export type Role = 'SUPER_ADMIN' | 'CA_ADMIN' | 'CA_STAFF' | 'CLIENT';
export type TenantStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'SUSPENDED';
export type RegistrationStatus = 'PENDING' | 'APPROVED' | 'REJECTED';
export type DocumentStatus =
  | 'UPLOADED'
  | 'UNDER_REVIEW'
  | 'APPROVED'
  | 'REJECTED'
  | 'ARCHIVED';
export type TaskStatus =
  | 'PENDING'
  | 'IN_PROGRESS'
  | 'UNDER_REVIEW'
  | 'COMPLETED'
  | 'CANCELLED'
  | 'OVERDUE';
export type FilingStatus =
  | 'DRAFT'
  | 'SUBMITTED'
  | 'ACKNOWLEDGED'
  | 'ACCEPTED'
  | 'REJECTED'
  | 'REVISED';
export type Priority = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
export type ServiceCategory =
  | 'TAXATION'
  | 'AUDIT'
  | 'COMPLIANCE'
  | 'REGISTRATION'
  | 'ADVISORY'
  | 'ACCOUNTING'
  | 'OTHER';
export type NotificationType =
  | 'REGISTRATION'
  | 'APPROVAL'
  | 'REJECTION'
  | 'DOCUMENT_UPLOAD'
  | 'TASK_ASSIGNED'
  | 'TASK_UPDATED'
  | 'DEADLINE_REMINDER'
  | 'FILING_SUBMITTED'
  | 'SERVICE_REQUEST'
  | 'GENERAL';
export type NotificationStatusEnum = 'UNREAD' | 'READ' | 'ARCHIVED';

// ───── Auth ─────
export interface LoginRequest {
  email: string;
  password: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  userId: UUID;
  email: string;
  fullName: string;
  role: Role;
  tenantId?: UUID | null;
  tenantName?: string | null;
}

// ───── User ─────
export interface UserResponse {
  id: UUID;
  fullName: string;
  email: string;
  phone?: string;
  role: Role;
  tenantId?: UUID;
  tenantName?: string;
  active: boolean;
  emailVerified: boolean;
  lastLoginAt?: ISODate;
  createdAt: ISODate;
}

// ───── Tenant (firm) ─────
export interface TenantResponse {
  id: UUID;
  firmName: string;
  slug?: string;
  firmEmail?: string;
  firmPhone?: string;
  registrationNumber?: string;
  gstNumber?: string;
  address?: string;
  city?: string;
  state?: string;
  country?: string;
  postalCode?: string;
  website?: string;
  status: TenantStatus;
  approvedAt?: ISODate;
  rejectionReason?: string;
  createdAt: ISODate;
}

// ───── Firm registration ─────
export interface FirmRegistrationRequestDto {
  firmName: string;
  firmEmail: string;
  firmPhone?: string;
  adminFullName: string;
  adminEmail: string;
  adminPassword: string;
  registrationNumber?: string;
  gstNumber?: string;
  address?: string;
  city?: string;
  state?: string;
  country?: string;
  postalCode?: string;
  website?: string;
}

export interface FirmRegistrationResponse {
  id: UUID;
  firmName: string;
  firmEmail: string;
  firmPhone?: string;
  adminFullName: string;
  adminEmail: string;
  registrationNumber?: string;
  gstNumber?: string;
  address?: string;
  city?: string;
  state?: string;
  country?: string;
  postalCode?: string;
  website?: string;
  status: RegistrationStatus;
  rejectionReason?: string;
  reviewedAt?: ISODate;
  createdTenantId?: UUID;
  createdAt: ISODate;
}

// ───── Client ─────
export interface ClientResponse {
  userId: UUID;
  fullName: string;
  email: string;
  phone?: string;
  active: boolean;
  panNumber?: string;
  gstNumber?: string;
  businessName?: string;
  businessType?: string;
  city?: string;
  state?: string;
  linkedFirmIds?: UUID[];
  createdAt: ISODate;
}

export interface ClientRegisterRequest {
  fullName: string;
  email: string;
  password: string;
  phone?: string;
  firmIds?: UUID[];
}

export interface LinkFirmsRequest {
  firmIds: UUID[];
}

// ───── Document ─────
export interface DocumentResponse {
  id: UUID;
  tenantId?: UUID;
  tenantName?: string;
  clientUserId?: UUID;
  clientName?: string;
  serviceId?: UUID;
  serviceName?: string;
  title: string;
  description?: string;
  originalFilename: string;
  contentType: string;
  fileSize: number;
  status: DocumentStatus;
  currentVersion: number;
  reviewedNotes?: string;
  createdAt: ISODate;
  updatedAt: ISODate;
}

export interface DocumentUploadRequest {
  tenantId: UUID;
  title: string;
  description?: string;
  serviceId?: UUID;
}

// ───── Task ─────
export interface TaskAssigneeSummary {
  userId: UUID;
  fullName: string;
  email: string;
}

export interface TaskResponse {
  id: UUID;
  tenantId: UUID;
  clientUserId: UUID;
  clientName?: string;
  serviceId?: UUID;
  serviceName?: string;
  title: string;
  description?: string;
  status: TaskStatus;
  priority: Priority;
  dueDate?: LocalDate;
  progressPercent?: number;
  completionNotes?: string;
  assignees?: TaskAssigneeSummary[];
  createdAt: ISODate;
  updatedAt: ISODate;
}

export interface TaskCreateRequest {
  clientUserId: UUID;
  serviceId?: UUID;
  title: string;
  description?: string;
  priority: Priority;
  dueDate?: LocalDate;
  assigneeUserIds?: UUID[];
}

export interface TaskUpdateRequest {
  title?: string;
  description?: string;
  status?: TaskStatus;
  priority?: Priority;
  dueDate?: LocalDate;
  progressPercent?: number;
  completionNotes?: string;
}

// ───── Filing ─────
export interface FilingResponse {
  id: UUID;
  tenantId: UUID;
  clientUserId: UUID;
  clientName?: string;
  serviceId?: UUID;
  serviceName?: string;
  filingType: string;
  period?: string;
  financialYear?: string;
  referenceNumber?: string;
  acknowledgementNumber?: string;
  status: FilingStatus;
  dueDate?: LocalDate;
  submittedAt?: ISODate;
  remarks?: string;
  createdAt: ISODate;
}

export interface FilingCreateRequest {
  clientUserId: UUID;
  serviceId?: UUID;
  filingType: string;
  period?: string;
  financialYear?: string;
  dueDate?: LocalDate;
  remarks?: string;
}

// ───── Service ─────
export interface ServiceResponse {
  id: UUID;
  code: string;
  name: string;
  description?: string;
  category: ServiceCategory;
  active: boolean;
}

export interface ServiceCreateRequest {
  code: string;
  name: string;
  description?: string;
  category: ServiceCategory;
}

export interface FirmServiceResponse {
  mappingId?: UUID;
  serviceId: UUID;
  code: string;
  name: string;
  description?: string;
  category: ServiceCategory;
  basePrice?: number;
  customNotes?: string;
  offered: boolean;
}

export interface FirmServiceItem {
  serviceId: UUID;
  basePrice?: number;
  customNotes?: string;
  offered?: boolean;
}

export interface FirmServiceSelectionRequest {
  services: FirmServiceItem[];
}

// ───── Staff ─────
export interface StaffCreateRequest {
  fullName: string;
  email: string;
  password: string;
  phone?: string;
}

// ───── Firm approval ─────
export interface FirmApprovalRequest {
  rejectionReason?: string;
}

// ───── Dashboard ─────
export interface DashboardResponse {
  totalClients: number;
  totalDocuments: number;
  totalTasks: number;
  totalServices: number;
  totalFilings: number;
  tasksByStatus: Record<string, number>;
  documentsByStatus: Record<string, number>;
  filingsByStatus: Record<string, number>;
  overdueTasksCount: number;
  pendingDocumentsCount: number;
  workProgressPercent?: number;
}

export interface SuperAdminDashboardResponse {
  totalFirms: number;
  approvedFirms: number;
  pendingFirms: number;
  rejectedFirms: number;
  totalClients: number;
  totalDocuments: number;
  totalTasks: number;
  totalServices: number;
  totalUsers: number;
}

export type ClientDashboardResponse = Record<string, unknown> & {
  linkedFirmIds?: UUID[];
  documents?: Record<string, number>;
  tasks?: Record<string, number>;
  filings?: Record<string, number>;
};

// ───── Service document workflow ─────
export type ServiceRequestStatus =
  | 'DRAFT'
  | 'SUBMITTED'
  | 'UNDER_REVIEW'
  | 'COMPLETED'
  | 'CANCELLED';

export interface ServiceDocumentTemplateResponse {
  id: UUID;
  code: string;
  label: string;
  description?: string;
  allowedTypes?: string;
  required: boolean;
  displayOrder: number;
}

export interface ServiceDocumentTemplateRequest {
  code: string;
  label: string;
  description?: string;
  allowedTypes?: string;
  required: boolean;
  displayOrder?: number;
}

// ───── Service Form Templates ─────
export interface FormFieldResponse {
  id: UUID;
  fieldKey: string;
  label: string;
  placeholder?: string;
  description?: string;
  fieldType: string; // TEXT, NUMBER, EMAIL, DATE, TEXTAREA, SELECT, CHECKBOX, RADIO, CURRENCY
  validationPattern?: string;
  validationMessage?: string;
  options?: string; // JSON string for SELECT, RADIO, CHECKBOX
  required: boolean;
  displayOrder: number;
  visibilityCondition?: string;
  active: boolean;
}

export interface ServiceFormTemplateResponse {
  id: UUID;
  serviceId: UUID;
  title: string;
  description?: string;
  instructions?: string;
  fields: FormFieldResponse[];
  active: boolean;
}

// ───── OCR Form Templates ─────
export interface OcrFieldResponse {
  id: UUID;
  fieldKey: string;
  label: string;
  description?: string;
  dataType: string; // STRING, NUMBER, DATE, EMAIL, PHONE, CURRENCY
  validationPattern?: string;
  validationMessage?: string;
  required: boolean;
  displayOrder: number;
  helpText?: string;
  active: boolean;
}

export interface OcrFormTemplateResponse {
  id: UUID;
  code: string;
  name: string;
  description?: string;
  serviceId?: UUID;
  filingType?: string;
  documentType?: string;
  fields: OcrFieldResponse[];
  active: boolean;
}

export interface ChecklistItemResponse {
  templateId: UUID;
  code: string;
  label: string;
  description?: string;
  allowedTypes?: string;
  required: boolean;
  displayOrder: number;
  submitted: boolean;
  documentId?: UUID;
  documentTitle?: string;
  originalFilename?: string;
  fileSize?: number;
  uploadedAt?: ISODate;
  ocrStatus?: string;
}

export interface ClientServiceRequestResponse {
  id: UUID;
  tenantId: UUID;
  tenantName?: string;
  clientUserId: UUID;
  clientName?: string;
  serviceId: UUID;
  serviceCode?: string;
  serviceName?: string;
  status: ServiceRequestStatus;
  notes?: string;
  submittedAt?: ISODate;
  completedAt?: ISODate;
  createdAt?: ISODate;
  totalRequired: number;
  completedRequired: number;
  items?: ChecklistItemResponse[];
}

export interface CreateServiceRequestDto {
  tenantId: UUID;
  serviceId: UUID;
  notes?: string;
}

// ───── AI Chat ─────
export interface ChatTurn {
  role: 'user' | 'assistant';
  content: string;
}

export interface ChatRequestDto {
  message: string;
  history?: ChatTurn[];
}

export interface ChatResponseDto {
  reply: string;
  live: boolean;
  model?: string;
}

// ───── OCR / Verification / Auto-filing ─────
export type OcrStatus = 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED';
export type VerificationStatus = 'UNVERIFIED' | 'VERIFIED' | 'REJECTED';
export type AutoFilingStatus =
  | 'NOT_STARTED'
  | 'IN_PROGRESS'
  | 'FILED'
  | 'FAILED';

export interface OcrStatusResponse {
  documentId: UUID;
  status: OcrStatus;
  progress?: number;
  startedAt?: ISODate;
  completedAt?: ISODate;
  errorMessage?: string;
}

export interface ExtractedData {
  name?: string;
  pan?: string;
  gstin?: string;
  amount?: number;
  rawText?: string;
  confidence?: number;
}

export interface ExtractedDataResponse {
  documentId: UUID;
  ocrStatus: OcrStatus;
  verificationStatus: VerificationStatus;
  extracted: ExtractedData;
  verifiedAt?: ISODate;
  verifiedBy?: string;
}

export interface VerifyDocumentRequest {
  name: string;
  pan: string;
  gstin?: string;
  amount: number;
  notes?: string;
}

export interface FilingStatusResponse {
  documentId: UUID;
  status: AutoFilingStatus;
  acknowledgementId?: string;
  referenceNumber?: string;
  lastUpdatedAt?: ISODate;
  submittedAt?: ISODate;
  errorMessage?: string;
  retryCount?: number;
  /** Service code that handled this filing (e.g. GST_FILING). */
  serviceCode?: string;
  /** Human-readable service name for badges. */
  serviceName?: string;
  /** Service-specific success copy (e.g. "Filed to GST system"). */
  serviceMessage?: string;
}

// ───── Notification ─────
export interface NotificationResponse {
  id: UUID;
  type: NotificationType;
  status: NotificationStatusEnum;
  title: string;
  message?: string;
  linkUrl?: string;
  referenceId?: UUID;
  createdAt: ISODate;
}
