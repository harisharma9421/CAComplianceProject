import { apiRequest, http } from './http';
import type { ChatRequestDto, ChatResponseDto } from '@/types/api';

export const chatService = {
  /** Chat turns don't need toasts on failure — the widget surfaces errors inline. */
  send(payload: ChatRequestDto) {
    return apiRequest<ChatResponseDto>(() =>
      http.post('/chat', payload, { _silent: true }),
    );
  },
};
