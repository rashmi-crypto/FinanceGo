package com.rashmi.FinanceGo.crypto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CurrentDataKeyTest {
@AfterEach
void cleanUp() {
    CurrentDataKey.clear();
}

@Test
void require_returnsTheKey_afterSet() {
    byte[] key = new byte[]{1,2,3};
    CurrentDataKey.set(key);
    assertSame(key, CurrentDataKey.require());
}
@Test
    void require_throws_whenNoKeySet()
{
    assertThrows(CryptoException.class, CurrentDataKey::require);
}
@Test
    void clear_removesAndWipesTheKey()
{
    byte[] key = new byte[]{5,6,7};
    CurrentDataKey.set(key);
    CurrentDataKey.clear();
    assertThrows(CryptoException.class, CurrentDataKey::require);
    assertArrayEquals(new byte[]{0, 0, 0}, key);
}
}
