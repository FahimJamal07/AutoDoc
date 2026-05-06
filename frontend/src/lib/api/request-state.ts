import { create } from 'zustand';

export interface ActiveRequestInfo {
  id: string;
  method?: string;
  url?: string;
  startedAt: number;
}

interface RequestState {
  activeCount: number;
  activeRequests: Record<string, ActiveRequestInfo>;
}

interface RequestActions {
  beginRequest: (request: ActiveRequestInfo) => void;
  endRequest: (requestId: string) => void;
  clearRequests: () => void;
}

const initialState: RequestState = {
  activeCount: 0,
  activeRequests: {},
};

export const useApiRequestStore = create<RequestState & RequestActions>()((set) => ({
  ...initialState,
  beginRequest: (request) =>
    set((state) => ({
      activeCount: state.activeCount + 1,
      activeRequests: {
        ...state.activeRequests,
        [request.id]: request,
      },
    })),
  endRequest: (requestId) =>
    set((state) => {
      if (!state.activeRequests[requestId]) {
        return state;
      }

      const activeRequests = { ...state.activeRequests };
      delete activeRequests[requestId];

      return {
        activeCount: Math.max(0, state.activeCount - 1),
        activeRequests,
      };
    }),
  clearRequests: () => set(initialState),
}));

export function useApiLoadingState() {
  return useApiRequestStore((state) => ({
    activeCount: state.activeCount,
    isLoading: state.activeCount > 0,
  }));
}
