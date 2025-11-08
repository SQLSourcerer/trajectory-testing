/**
 * Generates a `scale` function that maps from `domain` to `range`.
 * `scale.inverse()` returns a function that maps from `range` to `domain`
 */
export default function linear(domain: [number, number], range: [number, number]) {
	const d0 = domain[0];
	const r0 = range[0];
	const m = (range[1] - r0) / (domain[1] - d0);

	function scale(num: number) {
		return r0 + (num - d0) * m;
	}

	scale.inverse = () => linear(range, domain);

	return scale;
}
