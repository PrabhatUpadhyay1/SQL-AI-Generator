'use client';

import React from 'react';

interface ResultTableProps {
  data: Array<Record<string, any>>;
  sql: string;
}

export const ResultTable: React.FC<ResultTableProps> = ({ data, sql }) => {
  if (!data || data.length === 0) {
    return (
      <div className="mt-6 p-6 bg-yellow-50 border border-yellow-200 rounded-lg">
        <p className="text-yellow-800 font-medium">No results found</p>
        <p className="text-yellow-600 text-sm mt-2">Query: {sql}</p>
      </div>
    );
  }

  const columns = Object.keys(data[0]);

  return (
    <div className="mt-6">
      <div className="flex items-center justify-between mb-4">
        <h3 className="text-lg font-semibold text-gray-800">
          Results ({data.length} rows)
        </h3>
        <span className="text-sm text-gray-500">Query executed successfully</span>
      </div>

      <div className="overflow-x-auto border border-gray-200 rounded-lg shadow-sm">
        <table className="w-full text-sm">
          <thead className="bg-gray-100 border-b border-gray-200 sticky top-0">
            <tr>
              {columns.map((col) => (
                <th
                  key={col}
                  className="px-4 py-3 text-left font-semibold text-gray-700 whitespace-nowrap"
                >
                  {col}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {data.map((row, idx) => (
              <tr
                key={idx}
                className="border-b border-gray-200 hover:bg-gray-50 transition-colors"
              >
                {columns.map((col) => (
                  <td key={`${idx}-${col}`} className="px-4 py-3 text-gray-700">
                    <span className="break-words max-w-xs">
                      {row[col] === null ? (
                        <span className="text-gray-400 italic">NULL</span>
                      ) : typeof row[col] === 'object' ? (
                        JSON.stringify(row[col])
                      ) : (
                        String(row[col])
                      )}
                    </span>
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};
