<script lang="ts">
	import type { Snippet } from 'svelte';
	import { getChartContext } from './Chart.svelte';

	const { x_scale, y_scale } = getChartContext();

	let { x, y, children }: { x: number; y: number; children: Snippet } = $props();
</script>

<div class="pancake-point" style="left: {$x_scale(x)}%; top: {$y_scale(y)}%">
	{@render children?.()}
</div>

<style>
	.pancake-point {
		position: absolute;
		width: 0;
		height: 0;
	}
</style>
