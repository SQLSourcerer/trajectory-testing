<script lang="ts" generics="T">
	import { createEventDispatcher } from 'svelte';
	import { getChartContext } from './Chart.svelte';
	import Quadtree from '../utils/Quadtree.js';
	import { type Accessor } from '../utils/accessors';

	let {
		data,
		x,
		y,
		radius = Infinity,
		closest // exposing the prop lets consumers use let: or bind:
	}: {
		data: T[];
		x: Accessor<T>;
		y: Accessor<T>;
		radius: number;
		closest: T | null | undefined;
	} = $props();

	const { pointer, x_scale, y_scale, x_scale_inverse, y_scale_inverse, width, height } =
		getChartContext();
	const dispatch = createEventDispatcher();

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

<slot {closest} />
