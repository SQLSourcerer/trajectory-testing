<script lang="ts">
	import { getChartContext } from './Chart.svelte';

	let { x1 = 0, x2 = 1, y1 = 0, y2 = 1 } = $props();

	const { x_scale, y_scale } = getChartContext();

	let style = $state<string>();

	$effect(() => {
		const _x1 = $x_scale(x1);
		const _x2 = $x_scale(x2);
		const _y1 = $y_scale(y1);
		const _y2 = $y_scale(y2);

		const left = Math.min(_x1, _x2);
		const right = Math.max(_x1, _x2);
		const top = Math.min(_y1, _y2);
		const bottom = Math.max(_y1, _y2);

		const width = right - left;
		const height = bottom - top;

		style = `left: ${left}%; bottom: ${100 - bottom}%; width: ${right - left}%; height: ${height}%;`;
	});
</script>

<div class="pancake-box" {style}>
	<slot />
</div>

<style>
	.pancake-box {
		position: absolute;
	}
</style>
