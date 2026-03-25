import { createRouter, createRoute, createRootRoute, Outlet } from "@tanstack/react-router";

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

function LoginPage() {
  return (
    <div className="w-full max-w-md p-8 bg-[#1a1d23] rounded-lg shadow-lg">
      <h2 className="text-2xl font-bold mb-6 text-center">Login</h2>
      <form className="space-y-4">
        <div>
          <label htmlFor="email" className="block text-sm mb-1">Email</label>
          <input
            type="email"
            id="email"
            className="w-full px-4 py-2 bg-[#2c3038] rounded border border-gray-600 focus:border-blue-500 focus:outline-none"
            placeholder="you@example.com"
          />
        </div>
        <div>
          <label htmlFor="password" className="block text-sm mb-1">Password</label>
          <input
            type="password"
            id="password"
            className="w-full px-4 py-2 bg-[#2c3038] rounded border border-gray-600 focus:border-blue-500 focus:outline-none"
            placeholder="********"
          />
        </div>
        <button
          type="submit"
          className="w-full py-2 bg-blue-500 text-white rounded hover:bg-blue-600 transition-colors"
        >
          Login
        </button>
      </form>
      <p className="mt-4 text-center text-sm">
        Don't have an account?{" "}
        <a href="/register" className="text-blue-400 hover:underline">
          Register
        </a>
      </p>
    </div>
  );
}

function RegisterPage() {
  return (
    <div className="w-full max-w-md p-8 bg-[#1a1d23] rounded-lg shadow-lg">
      <h2 className="text-2xl font-bold mb-6 text-center">Register</h2>
      <form className="space-y-4">
        <div>
          <label htmlFor="name" className="block text-sm mb-1">Name</label>
          <input
            type="text"
            id="name"
            className="w-full px-4 py-2 bg-[#2c3038] rounded border border-gray-600 focus:border-blue-500 focus:outline-none"
            placeholder="John Doe"
          />
        </div>
        <div>
          <label htmlFor="email" className="block text-sm mb-1">Email</label>
          <input
            type="email"
            id="email"
            className="w-full px-4 py-2 bg-[#2c3038] rounded border border-gray-600 focus:border-blue-500 focus:outline-none"
            placeholder="you@example.com"
          />
        </div>
        <div>
          <label htmlFor="password" className="block text-sm mb-1">Password</label>
          <input
            type="password"
            id="password"
            className="w-full px-4 py-2 bg-[#2c3038] rounded border border-gray-600 focus:border-blue-500 focus:outline-none"
            placeholder="********"
          />
        </div>
        <div>
          <label htmlFor="confirmPassword" className="block text-sm mb-1">Confirm Password</label>
          <input
            type="password"
            id="confirmPassword"
            className="w-full px-4 py-2 bg-[#2c3038] rounded border border-gray-600 focus:border-blue-500 focus:outline-none"
            placeholder="********"
          />
        </div>
        <button
          type="submit"
          className="w-full py-2 bg-green-500 text-white rounded hover:bg-green-600 transition-colors"
        >
          Register
        </button>
      </form>
      <p className="mt-4 text-center text-sm">
        Already have an account?{" "}
        <a href="/login" className="text-blue-400 hover:underline">
          Login
        </a>
      </p>
    </div>
  );
}

const routeTree = rootRoute.addChildren([indexRoute, loginRoute, registerRoute]);

export const router = createRouter({ routeTree });

declare module "@tanstack/react-router" {
  interface Register {
    router: typeof router;
  }
}
