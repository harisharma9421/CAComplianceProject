import { apiRequest, http } from './http';
import type { NotificationResponse, PageResponse, Pageable, UUID } from '@/types/api';

function pageParams(pageable?: Pageable) {
  const { page = 0, size = 10, sort } = pageable ?? {};
  return { page, size, ...(sort ? { sort } : {}) };
}

export const notificationService = {
  list(pageable?: Pageable) {
    return apiRequest<PageResponse<NotificationResponse>>(() =>
      http.get('/notifications', { params: pageParams(pageable) }),
    );
  },
  unreadCount() {
    return apiRequest<{ unread: number }>(() => http.get('/notifications/unread-count'));
  },
  markRead(id: UUID) {
    return apiRequest<NotificationResponse>(() => http.post(`/notifications/${id}/read`));
  },
};
