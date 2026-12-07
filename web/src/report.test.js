import { test, expect } from 'vitest';
import { strip, validateDescription } from './report';
test('uses Java strip semantics and UTF16 boundaries', () => {
  expect(strip('\u2003x\n')).toBe('x');
  expect(strip('\u00a0')).toBe('\u00a0');
  expect(validateDescription(' \n')).toBeTruthy();
  expect(validateDescription('😀'.repeat(1000))).toBe('');
  expect(validateDescription('😀'.repeat(1001))).toBeTruthy();
  expect(validateDescription('\ud800')).toBeTruthy();
  expect(validateDescription('\0')).toBeTruthy();
});
