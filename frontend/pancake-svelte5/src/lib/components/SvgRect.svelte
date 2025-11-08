<script lang="ts">
	import { getChartContext } from './Chart.svelte';

	let { x1 = 0, x2 = 1, y1 = 0, y2 = 1 } = $props();

	const { x_scale, y_scale } = getChartContext();

	const left = $derived($x_scale(x1));
	const right = $derived($x_scale(x2));
	const top = $derived($y_scale(y1));
	const bottom = $derived($y_scale(y2));
</script>

<slot
	x={Math.min(left, right)}
	y={Math.min(top, bottom)}
	width={Math.abs(right - left)}
	height={Math.abs(bottom - top)}
/>
