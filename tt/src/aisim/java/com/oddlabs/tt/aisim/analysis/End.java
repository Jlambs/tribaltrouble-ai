package com.oddlabs.tt.aisim.analysis;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Map;

/**
 * How a game ended: the {@code end} field of its result row and of its game file's end line. Only elim and timeout
 * games have a winner and count; the others are listed as failed.
 */
public enum End {
    /** One team has no player left standing, by the engine's rule or by the harness's collapse rule. */
    elim,
    /**
     * The time limit came first: a draw. (Runs before timeouts were draws gave the game to a team with a strength
     * margin of 0.10 or more; their rows keep that winner.)
     */
    timeout,
    /** An exception escaped an AI or the engine while the game ran. */
    crash,
    /** The simulation stopped advancing, and the worker's watchdog ended the game. */
    hang,
    /**
     * The game could not be played as set up: an AI failed to start or to link against the engine, the worker JVM
     * died, the harness failed, or the game's map generator could not make the map ({@link #NO_MAP}). When the first
     * games of a run all end this way, not counting those without a map, the rest would too.
     */
    error;

    /**
     * The result row field, true, of an error game whose map the game's map generator could not make (on small maps,
     * no building ground for every start of many players). That depends only on the map and the number of players,
     * which every rotation of a map shares, never on the build or the AIs.
     */
    public static final String NO_MAP = "noMap";

    /** Whether the game played to its end, so it counts and its JVM's static engine state is intact. */
    public boolean normal() {
        return this == elim || this == timeout;
    }

    /** The end of a result row's {@code end} value; null for a value that names none. */
    public static @Nullable End of(@Nullable Object row_end) {
        for (End end : values()) {
            if (end.name().equals(row_end)) {
                return end;
            }
        }
        return null;
    }

    /** Whether the game of result row {@code row} played to its end, so its worker JVM can play another. */
    public static boolean endedNormally(@NonNull Map<String, Object> row) {
        End end = of(row.get("end"));
        return end != null && end.normal();
    }

    /** Whether result row {@code row} is a game whose map could not be made ({@link #NO_MAP}). */
    public static boolean noMap(@NonNull Map<String, Object> row) {
        return Boolean.TRUE.equals(row.get(NO_MAP));
    }

    /**
     * Whether the worker JVM of result row {@code row} can play another game: its game played to its end, or never
     * started because its map could not be made, which leaves no engine state behind.
     */
    public static boolean workerIntact(@NonNull Map<String, Object> row) {
        return endedNormally(row) || noMap(row);
    }
}
