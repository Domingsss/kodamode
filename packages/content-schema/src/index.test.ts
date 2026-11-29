import { describe, expect, it } from 'vitest';
import { localeSchema, SUPPORTED_LOCALES } from './index';

describe('localeSchema', () => {
  it('accepts supported locales (en, ja)', () => {
    for (const locale of SUPPORTED_LOCALES) {
      expect(localeSchema.parse(locale)).toBe(locale);
    }
  });

  it('rejects unsupported locales', () => {
    expect(localeSchema.safeParse('pt').success).toBe(false);
    expect(localeSchema.safeParse('').success).toBe(false);
  });
});
