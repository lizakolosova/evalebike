import { createComparisonHandler } from './select-test.js';

const handler = createComparisonHandler("compareButton", "/tests/executions/compare");
window.toggleSelection = handler.toggleSelection;
window.compareExecutions = handler.compareExecutions;
