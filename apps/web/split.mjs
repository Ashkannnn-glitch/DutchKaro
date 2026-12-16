function money(value) {
  if (!Number.isSafeInteger(value) || value < 0) throw new RangeError('Expected nonnegative integer paise')
}
export function split(total, count) {
  money(total)
  if (!total || !Number.isInteger(count) || count < 2 || count > 1000)
    throw new RangeError('Use a positive total and 2 to 1000 people')
  const base = Math.floor(total / count)
  const shares = Array.from({length: count}, (_, i) => base + Number(i < total % count))
  return {shares, expense: shares[0], receive: total - shares[0]}
}
export function crossed(before, after, limit) {
  for (const value of [before, after, limit]) money(value)
  if (!limit) throw new RangeError('Limit must be positive')
  return before < limit && after >= limit
}
