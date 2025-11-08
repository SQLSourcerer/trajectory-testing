<script lang="ts">
	import { getChartContext } from './Chart.svelte';

	const { x_scale, y_scale } = getChartContext();
	let {
		x,
		y
	}: {
		x: number;
		y: number;
	} = $props();

	let d = $state<string>();
	$effect(() => {
		const _x = $x_scale(x);
		const _y = $y_scale(y);

		d = `M${_x} ${_y} A0 0 0 0 1 ${_x + 0.0001} ${_y + 0.0001}`;
	});
</script>

<slot {d} />
