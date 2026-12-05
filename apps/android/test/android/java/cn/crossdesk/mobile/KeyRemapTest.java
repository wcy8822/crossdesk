package cn.crossdesk.mobile;

import android.view.KeyEvent;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import static org.junit.Assert.*;

/** Custom user key mapping sits behind the built-in replacements and passes through when absent. */
@RunWith(AndroidJUnit4.class)
public class KeyRemapTest {
    private static final class Codes implements RemotePhysicalKeyboard.Sender {
        final TreeSet<Integer> downs = new TreeSet<>(), ups = new TreeSet<>();
        public void key(int code, boolean down) { (down ? downs : ups).add(code); }
    }

    private static KeyEvent press(int keyCode) {
        // The (action, code) constructor stays in Java: repeat 0, device 0, scan code 0,
        // so the Esc-back rule can never match and no repeat branch is taken.
        return new KeyEvent(KeyEvent.ACTION_DOWN, keyCode);
    }

    @Test public void disabledMappingPassesThrough() {
        Codes codes = new Codes();
        RemotePhysicalKeyboard keyboard = new RemotePhysicalKeyboard(codes);
        Map<Integer, Integer> mapping = new HashMap<>();
        mapping.put(KeyEvent.KEYCODE_F1, 0x5B);
        keyboard.setCustomRemap(mapping, false);
        assertTrue(keyboard.down(press(KeyEvent.KEYCODE_F1), true, code -> true));
        assertEquals(KeyMap.windowsCode(KeyEvent.KEYCODE_F1), (int) codes.downs.first());
    }

    @Test public void enabledMappingReplacesCode() {
        Codes sender = new Codes();
        RemotePhysicalKeyboard keyboard = new RemotePhysicalKeyboard(sender);
        Map<Integer, Integer> mapping = new HashMap<>();
        mapping.put(KeyEvent.KEYCODE_F1, 0x5B);
        keyboard.setCustomRemap(mapping, true);
        assertTrue(keyboard.down(press(KeyEvent.KEYCODE_F1), true, code -> true));
        assertEquals(0x5B, (int) sender.downs.first());
        keyboard.up(press(KeyEvent.KEYCODE_F1).getDeviceId(), KeyEvent.KEYCODE_F1);
        assertTrue(sender.ups.contains(0x5B));
    }

    @Test public void enabledMappingPassesThroughUnmappedKeys() {
        Codes sender = new Codes();
        RemotePhysicalKeyboard keyboard = new RemotePhysicalKeyboard(sender);
        Map<Integer, Integer> mapping = new HashMap<>();
        mapping.put(KeyEvent.KEYCODE_F1, 0x5B);
        keyboard.setCustomRemap(mapping, true);
        assertTrue(keyboard.down(press(KeyEvent.KEYCODE_A), true, code -> true));
        assertEquals((int) KeyMap.windowsCode(KeyEvent.KEYCODE_A), (int) sender.downs.first());
    }

    @Test public void builtInRightCtrlAsWinWinsOverUserMapping() {
        Codes sender = new Codes();
        RemotePhysicalKeyboard keyboard = new RemotePhysicalKeyboard(sender);
        keyboard.setRightCtrlAsWin(true);
        Map<Integer, Integer> mapping = new HashMap<>();
        mapping.put(KeyEvent.KEYCODE_CTRL_RIGHT, 0x21);
        keyboard.setCustomRemap(mapping, true);
        assertTrue(keyboard.down(press(KeyEvent.KEYCODE_CTRL_RIGHT), true, code -> true));
        assertEquals(0x5B, (int) sender.downs.first());
    }
}
