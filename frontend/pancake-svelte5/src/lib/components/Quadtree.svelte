<script lang="ts" generics="T">
	import { getChartContext } from './Chart.svelte';
	import Quadtree from '../utils/Quadtree.js';
	import { type Accessor } from '../utils/accessors';
	import type { Snippet } from 'svelte';

	let {
		data,
		x,
		y,
		radius = Infinity,
		slot
	}: {
		data: T[];
		x: Accessor<T>;
		y: Accessor<T>;
		radius: number;
		slot: Snippet<[{ closest: T | null | undefined }]>;
	} = $props();

	let closest = $state<T | null | undefined>();

	const { pointer, x_scale, y_scale, x_scale_inverse, y_scale_inverse, width, height } =
		getChartContext();

	const quadtree = $derived(new Quadtree(data));
	$effect(() => quadtree.update(x, y, $x_scale, $y_scale));

	// track reference changes, to trigger updates sparingly
	let prev_closest = $state<T | null | undefined>();
	let next_closest = $state<T | null | undefined>();

	$effect(() => {
		next_closest =
			$pointer !== null
				? quadtree.find($pointer.left, $pointer.top, $width, $height, radius)
				: null;
	});

	$effect(() => {
		if (next_closest !== prev_closest) {
			closest = prev_closest = next_closest;
		}
	});
</script>

{@render slot({ closest })}
