import { createRouter } from 'sv-router';
import Home from './Home.svelte';
import Trajectory from './Trajectory.svelte';

export const { p, navigate, isActive, route } = createRouter({
	'/': Home,
	'/trajectory': Trajectory
});
