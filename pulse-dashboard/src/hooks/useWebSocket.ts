/**
 * WebSocket Hook
 */
import { useEffect, useRef } from 'react';
import SockJS from 'sockjs-client';
import { Client, IMessage } from '@stomp/stompjs';

export const useWebSocket = (
  topic: string,
  onMessage: (message: any) => void,
  enabled: boolean = true
) => {
  const clientRef = useRef<Client | null>(null);

  useEffect(() => {
    if (!enabled) return;

    const wsUrl = process.env.REACT_APP_WS_URL || 'http://localhost:8082/ws';
    const socket = new SockJS(wsUrl);

    const client = new Client({
      webSocketFactory: () => socket as any,
      reconnectDelay: 3000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,

      onConnect: () => {
        console.log(`WebSocket Connected to ${topic}`);

        client.subscribe(topic, (message: IMessage) => {
          try {
            const notification = JSON.parse(message.body);
            onMessage(notification);
          } catch (error) {
            console.error('Failed to parse WebSocket message:', error);
          }
        });
      },

      onStompError: (frame) => {
        console.error('STOMP Error:', frame);
      },

      onDisconnect: () => {
        console.log('WebSocket Disconnected');
      }
    });

    client.activate();
    clientRef.current = client;

    return () => {
      if (clientRef.current) {
        clientRef.current.deactivate();
      }
    };
  }, [topic, enabled, onMessage]);

  return clientRef.current;
};
