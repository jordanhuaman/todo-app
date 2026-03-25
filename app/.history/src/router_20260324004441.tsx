import { createRouter, createRoute, createRootRoute, Outlet } from "@tanstack/react-router";
import LoginPage from "./(page)/login";

const rootRoute = createRootRoute({
  component: () => (
    <div className="min-h-screen bg-[var(--base-bg-color)] flex items-center justify-center">
      <Outlet />
    </div>
  ),
});

const indexRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: "/",
  component: () => (
    <div className="text-center">
      <h1 className="text-3xl font-bold mb-4">Welcome to the App</h1>
      <div className="flex gap-4 justify-center">
        <a href="/login" className="px-4 py-2 bg-blue-500 text-white rounded hover:bg-blue-600">
          Login
        </a>
        <a href="/register" className="px-4 py-2 bg-green-500 text-white rounded hover:bg-green-600">
          Register
        </a>
      </div>
    </div>
  ),
});

const loginRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: "/login",
  component: LoginPage,
});

const registerRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: "/register",
  component: RegisterPage,
});

function RegisterPage() {
  return (
   
  );
}

const routeTree = rootRoute.addChildren([indexRoute, loginRoute, registerRoute]);

export const router = createRouter({ routeTree });

declare module "@tanstack/react-router" {
  interface Register {
    router: typeof router;
  }
}
