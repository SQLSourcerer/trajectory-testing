<script lang="ts" generics="T ">
	import Box from './Box.svelte';
	import { type Accessor } from '../utils/accessors';

	let {
		data,
		height = 1,
		x,
		y
	}: {
		data: T[];
		height: number;
		x: Accessor<T>;
		y: Accessor<T>;
	} = $props();
</script>

{#each data as d, i}
	<Box y1={y(d, i) - height / 2} y2={y(d, i) + height / 2} x1={0} x2={x(d, i)}>
		<slot value={d} first={i === 0} last={i === data.length - 1} />
	</Box>
{/each}
