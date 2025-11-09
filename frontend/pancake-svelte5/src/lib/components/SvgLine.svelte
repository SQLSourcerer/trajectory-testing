<script lang="ts" generics="T">
	import { getChartContext } from './Chart.svelte';
	import { type Accessor } from '../utils/accessors';
	import type { Snippet } from 'svelte';

	const { x_scale, y_scale } = getChartContext();

	let {
		data,
		x,
		y,
		slot
	}: {
		data: T[];
		x: Accessor<T>;
		y: Accessor<T>;
		slot: Snippet<[{ d: string }]>;
	} = $props();

	const d = $derived(
		'M' + data.map((d, i) => `${$x_scale(x(d, i))},${$y_scale(y(d, i))}`).join('L')
	);
</script>

{@render slot({ d })}
