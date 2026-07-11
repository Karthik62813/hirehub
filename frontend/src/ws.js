import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';
import { BASE } from './api';

// Opens an authenticated STOMP-over-WebSocket connection and calls onMessage(notification)
// whenever the server pushes to this user's private queue.
export function connectNotifications(token, onMessage) {
  const client = new Client({
    webSocketFactory: () => new SockJS(BASE + '/ws'),
    connectHeaders: { Authorization: 'Bearer ' + token },   // authenticates the CONNECT frame
    reconnectDelay: 3000,
    onConnect: () => {
      client.subscribe('/user/queue/notifications', (msg) => {
        try { onMessage(JSON.parse(msg.body)); } catch { /* ignore malformed */ }
      });
    },
  });
  client.activate();
  return client;   // caller calls client.deactivate() to close
}
