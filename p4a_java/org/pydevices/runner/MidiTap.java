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

    @Override
    public void onSend(byte[] data, int offset, int count, long timestamp) {
        byte[] copy = new byte[count];
        System.arraycopy(data, offset, copy, 0, count);
        synchronized (queue) {
            if (queue.size() < LIMIT) {
                queue.add(copy);
            }
        }
    }

    /** The oldest chunk of bytes received, or null when there is none. */
    public byte[] poll() {
        synchronized (queue) {
            return queue.poll();
        }
    }
}
