<script lang="ts" module>
	const trajOutput = z.object({
		t1: z.number(),
		t2: z.number(),
		t3: z.number(),
		tf: z.number(),
		aPeak: z.number(),
		points: z
			.object({
				t: z.number(),
				v: z.number(),
				a: z.number()
			})
			.array()
	});
</script>

<script lang="ts">
	import Chart from './lib/components/Chart.svelte';
	import SvgLine from './lib/components/SvgLine.svelte';
	import Svg from './lib/components/Svg.svelte';
	import Grid from './lib/components/Grid.svelte';
	import Quadtree from './lib/components/Quadtree.svelte';
	import Point from './lib/components/Point.svelte';
	import * as z from 'zod';

	let startingAcceleration = $state(0);
	let maxAccel = $state(515);
	let maxJerk = $state(3000);
	let startingVelocity = $state(0);
	let endingVelocity = $state(1800);

	import { createQuery } from '@tanstack/svelte-query';

	const query = createQuery(() => ({
		queryKey: [
			'trajectory',
			startingVelocity,
			startingAcceleration,
			endingVelocity,
			maxAccel,
			maxJerk
		],
		queryFn: async () => {
			const r = await fetch(
				'http://localhost:8080/trajectory?' +
					new URLSearchParams({
						v0: startingVelocity.toString(),
						v1: endingVelocity.toString(),
						a0: startingAcceleration.toString(),
						aMax: maxAccel.toString(),
						jMax: maxJerk.toString(),
						points: '500'
					}).toString()
			);
			return trajOutput.parse(await r.json());
		}
	}));

	const minx = 0;

	const profile = $derived(query.data);
	const time = $derived(profile && Math.ceil(profile.tf));
	const samples = $derived(time && Math.ceil(Math.ceil(600 / time) / 5) * 5 * time);
	const maxx = $derived(time);
	const miny = $derived(
		profile && Math.min(startingVelocity, endingVelocity, startingAcceleration, maxAccel, 0)
	);
	const maxy = $derived(
		Math.max(startingVelocity, endingVelocity, startingAcceleration, maxAccel, 0)
	);

	const data = $derived(
		profile &&
			profile.points.map((p) => ({
				time: p.t,
				velocity: p.v,
				acceleration: p.a
			}))
	);

	const pc = (x: number) => {
		return (100 * (x - minx)) / (maxx! - minx);
	};

	const points = $derived(
		data && [
			...data.map((a) => ({
				time: a.time,
				y: a.acceleration,
				value: +a.acceleration?.toFixed(1),
				units: 'ticks/s²',
				color: '#000088'
			})),
			...data.map((v) => ({
				time: v.time,
				y: v.velocity,
				value: +v.velocity?.toFixed(1),
				units: 'ticks/s',
				color: '#880000'
			}))
		]
	);
</script>

<svelte:head>
	<title>Pancake • Charts for Svelte apps</title>
</svelte:head>

<label>
	Start Accel:
	<input type="number" bind:value={startingAcceleration} /></label
>
<br />
<label>
	Max Accel:
	<input type="number" bind:value={maxAccel} /></label
>
<br />
<label>
	Max jerk:
	<input type="number" bind:value={maxJerk} /></label
>

<br />
<label>
	Starting velocity:
	<input type="number" bind:value={startingVelocity} /></label
>
<br />
<label>
	Ending velocity:
	<input type="number" bind:value={endingVelocity} /></label
>
<br />
<br />

Total time: {profile && +profile.tf.toFixed(4)}<br />
Samples: {samples} <br />
Samples/sec: {samples && time && samples / time} <br />

Min Y: {miny} <br />
Max Y: {maxy} <br />

<br />

<div class="chart">
	{#if data && points}
		<Chart x1={minx} x2={time!} y1={miny!} y2={maxy} clip={false}>
			<Grid vertical horizontal={false} ticks={undefined} count={5}>
				{#snippet slot({ value })}
					<div class="grid-line vertical"></div>
					<span class="time-label">{value}</span>
				{/snippet}
			</Grid>

			<Svg>
				<SvgLine {data} x={(p) => p.time} y={(p) => p.velocity}>
					{#snippet slot({ d })}
						<path class="velocity" {d} />
					{/snippet}
				</SvgLine>

				<SvgLine {data} x={(p) => p.time} y={(p) => p.acceleration}>
					{#snippet slot({ d })}
						<path class="acceleration" {d} />
					{/snippet}
				</SvgLine>
			</Svg>

			<Quadtree data={points} x={(d) => d.time} y={(d) => d.y} radius={Infinity}>
				{#snippet slot({ closest })}
					{#if closest}
						<Point x={closest.time} y={closest.y}>
							<div class="focus"></div>
							<div
								class="tooltip"
								style="transform: translate(-{pc(closest.time)}%,0);color:{closest.color}"
							>
								<strong style="text-wrap: nowrap">{+closest.time.toFixed(3)} s</strong>
								<span style="text-wrap: nowrap">{closest.value} {closest.units}</span>
							</div>
						</Point>
					{/if}
				{/snippet}
			</Quadtree>
		</Chart>
	{/if}
</div>

<style>
	path.velocity {
		stroke: #009900;
		stroke-linejoin: round;
		stroke-linecap: round;
		stroke-width: 2px;
		fill: none;
	}

	path.acceleration {
		stroke: #bc0000;
		stroke-linejoin: round;
		stroke-linecap: round;
		stroke-width: 2px;
		fill: none;
	}

	.chart {
		height: 400px;
	}

	.grid-line {
		position: relative;
		display: block;
	}

	.grid-line.horizontal {
		width: calc(100% + 2em);
		left: -2em;
		border-bottom: 1px dashed #ccc;
	}

	.grid-line.vertical {
		height: 100%;
		border-left: 1px dashed #ccc;
	}

	.grid-line span {
		position: absolute;
		left: 0;
		bottom: 2px;
		line-height: 1;
		font-family: sans-serif;
		font-size: 14px;
		color: #999;
	}

	.time-label {
		position: absolute;
		width: 4em;
		left: -2em;
		bottom: -30px;
		font-family: sans-serif;
		font-size: 14px;
		color: #999;
		text-align: center;
	}

	header {
		max-width: 56rem;
		margin: 0 auto;
	}

	.hero {
		margin: 0 auto 4em auto;
		max-width: 80em;
	}

	section {
		max-width: 56em;
		margin: 0 auto 4em auto;
	}

	h1 {
		font-size: 2.8em;
		text-transform: lowercase;
		font-weight: 400;
		margin: 0 0 0.5em 0;
	}

	small {
		color: #999;
		font-size: 0.5em;
		display: block;
	}

	.examples {
		max-width: 56rem;
		margin: 0 auto;
	}

	h2 {
		font-size: 2em;
	}

	/* .chart-grid {
		display: grid;
		grid-column-gap: 3em;
		grid-row-gap: 1em;
	} */

	@media (min-width: 480px) {
		h1 {
			font-size: 4em;
		}
	}

	@media (min-width: 960px) {
		/* .chart-grid {
			grid-template-columns: repeat(2, 1fr);
		} */
	}
</style>
