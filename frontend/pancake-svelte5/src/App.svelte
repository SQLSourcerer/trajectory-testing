<script lang="ts">
	import { QueryClient, QueryClientProvider } from '@tanstack/svelte-query';

	const queryClient = new QueryClient();

	import { Router } from 'sv-router';
	import './router.ts';
</script>

<a href="/">Home</a>
<a href="/trajectory">Trajectory</a>

<QueryClientProvider client={queryClient}>
	<Router />
</QueryClientProvider>
