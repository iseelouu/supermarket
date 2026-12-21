package org.supermarket.storage;

import org.supermarket.journal.EventLogEntry;
import org.supermarket.simulation.SimulationSession;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/**
 * Обеспечивает сохранение и восстановление состояния
 * симуляции супермаркета.
 */
public class SimulationStateStorage {

    private final JsonStorage storage = new JsonStorage();

    /**
     * Сохраняет текущее состояние симуляции.
     *
     * @param path путь к файлу
     * @param session текущая симуляция
     * @throws IOException если возникла ошибка записи
     */
    public void save(Path path, SimulationSession session)
            throws IOException {

        SimulationStateData state =
                SimulationStateData.fromSession(session);

        storage.save(path, state);
    }

    /**
     * Восстанавливает сохранённое состояние симуляции.
     *
     * @param path путь к файлу состояния
     * @return восстановленная симуляция
     * @throws IOException если возникла ошибка чтения
     * @throws InterruptedException если выполнение было прервано
     */
    public SimulationSession load(Path path)
            throws IOException, InterruptedException {

        SimulationStateData state = storage.load(
                path, SimulationStateData.class
        );

        if (state == null) {
            throw new IllegalArgumentException("Отсутствует состояние симуляции");
        }

        SimulationSession session = replay(
                state.input(), state.journal()
        );

        SimulationStateData restoredState =
                SimulationStateData.fromSession(session);

        if (!state.equals(restoredState)) {
            throw new IllegalStateException(
                    "Восстановленное состояние не совпадает с сохранённым"
            );
        }

        return session;
    }

    /**
     * Воспроизводит симуляцию по исходным данным и журналу событий.
     *
     * @param input исходные данные
     * @param journal журнал выполненных событий
     * @return восстановленная симуляция
     * @throws InterruptedException если выполнение было прервано
     */
    public SimulationSession replay(
            SimulationInput input,
            List<EventLogEntry> journal
    ) throws InterruptedException {

        if (input == null || journal == null) {
            throw new IllegalArgumentException("Некорректные данные для воспроизведения");
        }

        SimulationSession session = new SimulationSession(input);

        session.run(false, journal.size());

        if (!session.getJournal().equals(journal)) {
            throw new IllegalStateException(
                    "Журнал воспроизведённых событий не совпадает с исходным"
            );
        }

        return session;
    }

    /**
     * Воспроизводит симуляцию по журналу из JSON-файла.
     *
     * @param input исходные данные
     * @param path путь к файлу журнала
     * @return восстановленная симуляция
     * @throws IOException если возникла ошибка чтения
     * @throws InterruptedException если выполнение было прервано
     */
    public SimulationSession replay(SimulationInput input, Path path)
            throws IOException, InterruptedException {

        EventLogEntry[] entries = storage.load(
                path, EventLogEntry[].class
        );

        if (entries == null) {
            throw new IllegalArgumentException("Журнал событий отсутствует");
        }

        return replay(input, Arrays.asList(entries));
    }
}