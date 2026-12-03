/*
 * This project is licensed under the MIT license. Module model-view-viewmodel is using ZK framework licensed under LGPL (see lgpl-3.0.txt).
 *
 * The MIT License
 * Copyright © 2014-2022 Ilkka Seppälä
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package com.iluwatar.caching;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Unit tests for {@link LruCache}. */
class LruCacheTest {

  @Test
  void testGetAndEvictionOrder() {
    var cache = new LruCache(2);
    var user1 = new UserAccount("001", "John", "Bio 1");
    var user2 = new UserAccount("002", "Jane", "Bio 2");
    var user3 = new UserAccount("003", "Adam", "Bio 3");

    cache.set("001", user1);
    cache.set("002", user2);
    assertTrue(cache.isFull());
    assertEquals(user1, cache.getLruData());

    // Accessing 001 makes 002 the least recently used entry
    assertEquals(user1, cache.get("001"));
    assertEquals(user2, cache.getLruData());

    // Adding 003 should evict 002
    cache.set("003", user3);
    assertFalse(cache.contains("002"));
    assertTrue(cache.contains("001"));
    assertTrue(cache.contains("003"));
  }

  @Test
  void testGetLruDataWhenEmptyReturnsNull() {
    var cache = new LruCache(2);
    assertNull(cache.getLruData());
  }

  @Test
  void testZeroCapacityCacheDoesNotThrow() {
    var cache = new LruCache(0);
    var user1 = new UserAccount("001", "John", "Bio 1");

    cache.set("001", user1);
    assertNull(cache.get("001"));
    assertNull(cache.getLruData());
    assertTrue(cache.isFull());
  }

  @Test
  void testSetCapacityUpdatesSizeWhenShrinking() {
    var cache = new LruCache(3);
    cache.set("001", new UserAccount("001", "John", "Bio 1"));
    cache.set("002", new UserAccount("002", "Jane", "Bio 2"));

    cache.setCapacity(1);
    assertTrue(cache.getCacheDataInListForm().isEmpty());

    cache.set("003", new UserAccount("003", "Adam", "Bio 3"));
    assertTrue(cache.isFull());
    assertEquals(1, cache.getCacheDataInListForm().size());
  }
}
