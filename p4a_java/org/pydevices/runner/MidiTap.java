// SPDX-License-Identifier: MIT
package org.pydevices.runner;

import android.media.midi.MidiReceiver;
import java.util.ArrayDeque;

/**
 * Holds the MIDI an Android device sends until Python asks for it.
 *
 * pyjnius can implement interfaces but not subclass MidiReceiver, which is an
 * abstract class. Connect one to a device's output port with
 * MidiOutputPort.connect(tap); midiports.android then calls poll().
 */
public class MidiTap extends MidiReceiver {
    private static final int LIMIT = 4096;
    private final ArrayDeque<byte[]> queue = new ArrayDeque<>();
    private int dropped = 0;

    @Override
    public void onSend(byte[] data, int offset, int count, long timestamp) {
        byte[] copy = new byte[count];
        System.arraycopy(data, offset, copy, 0, count);
        synchronized (queue) {
            if (queue.size() < LIMIT) {
                queue.add(copy);
            } else {
                dropped++;
            }
        }
    }

    /** How many chunks were dropped because Python wasn't reading. */
    public int dropped() {
        synchronized (queue) {
            return dropped;
        }
    }

    /** The oldest chunk of bytes received, or null when there is none. */
    public byte[] poll() {
        synchronized (queue) {
            return queue.poll();
        }
    }
}
