package org.supermarket.journal;

import java.time.LocalDateTime;

/**
 * Представляет запись о выполненном событии симуляции.
 *
 * @param sequenceNumber порядковый номер события
 * @param eventType тип события
 * @param eventTime модельное время события
 */
public record EventLogEntry(int sequenceNumber, String eventType, LocalDateTime eventTime) {
}