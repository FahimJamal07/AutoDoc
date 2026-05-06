import React from 'react';

interface State {
  hasError: boolean;
  error?: Error | null;
}

export class ErrorBoundary extends React.Component<React.PropsWithChildren<unknown>, State> {
  constructor(props: React.PropsWithChildren<unknown>) {
    super(props);
    this.state = { hasError: false, error: null };
  }

  static getDerivedStateFromError(error: Error) {
    return { hasError: true, error };
  }

  componentDidCatch(error: Error, info: any) {
    // Could send to monitoring service here
    // console.error(error, info);
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="p-6 bg-red-50 rounded-md">
          <h3 className="text-lg font-semibold text-red-700">Something went wrong</h3>
          <p className="mt-2 text-sm text-red-600">{this.state.error?.message ?? 'Unexpected error'}</p>
        </div>
      );
    }

    return this.props.children as React.ReactElement;
  }
}
